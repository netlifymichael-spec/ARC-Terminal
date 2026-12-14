import com.arc.capital.engine.*
import java.io.File
import java.io.FileNotFoundException
import java.net.URL
import java.time.LocalDate
import java.time.YearMonth
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import java.util.zip.ZipInputStream

/**
 * Validates the ARC Capital engine on REAL Binance spot history (data.binance.vision, public, no key).
 * Usage: Validate <symbols,comma> <intervals,comma> [outFile]
 * Env: BASE_URL (default https://data.binance.vision), START_YM (default 2017-08), END_YM (default last full month)
 */
fun parseLine(line: String): Candle? {
    val p = line.split(",")
    if (p.size < 6) return null
    var t = p[0].toLongOrNull() ?: return null
    // Binance spot files from 2025 onward use microseconds; normalise to milliseconds.
    if (t > 100_000_000_000_000L) t /= 1000
    val o = p[1].toDoubleOrNull() ?: return null
    val h = p[2].toDoubleOrNull() ?: return null
    val l = p[3].toDoubleOrNull() ?: return null
    val c = p[4].toDoubleOrNull() ?: return null
    val v = p[5].toDoubleOrNull() ?: return null
    if (h < l || o <= 0 || c <= 0 || h < maxOf(o, c) - 1e-9 || l > minOf(o, c) + 1e-9) return null
    val trades = p.getOrNull(8)?.toIntOrNull() ?: 0
    val takerBuy = p.getOrNull(9)?.toDoubleOrNull() ?: 0.0
    return Candle(t, o, h, l, c, v, trades, takerBuy)
}

fun fetchMonth(base: String, symbol: String, interval: String, ym: YearMonth): List<Candle>? {
    val url = "$base/data/spot/monthly/klines/$symbol/$interval/$symbol-$interval-$ym.zip"
    repeat(3) { attempt ->
        try {
            URL(url).openStream().use { ins ->
                ZipInputStream(ins).use { z ->
                    z.nextEntry ?: return null
                    return z.bufferedReader().readLines().mapNotNull(::parseLine)
                }
            }
        } catch (e: FileNotFoundException) {
            return null
        } catch (e: Exception) {
            if (attempt == 2) { System.err.println("WARN $symbol $interval $ym: ${e.message}"); return null }
            Thread.sleep(1500)
        }
    }
    return null
}

fun intervalMs(i: String): Long = when (i) {
    "15m" -> 900_000L; "30m" -> 1_800_000L; "1h" -> 3_600_000L; "2h" -> 7_200_000L
    "4h" -> 14_400_000L; "1d" -> 86_400_000L
    else -> error("unsupported interval $i")
}

fun pct(x: Double) = String.format(Locale.US, "%.1f%%", x * 100)
fun num(x: Double) = if (x.isInfinite()) "inf" else String.format(Locale.US, "%.2f", x)
fun day(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString()

fun fmtRow(r: ComboResult): String {
    val s = r.screen; val h = r.holdout
    val verdict = if (r.holdoutPass) "PASS" else "FAIL"
    return "| ${r.id} | ${s.trades} | ${pct(s.winRate)} | ${num(s.avgR)} | ${num(r.train.profitFactor)}/${num(r.validation.profitFactor)} | ${r.yearsPositive}/${r.yearsTotal} | ${pct(s.maxDrawdown)} | ${num(h.profitFactor)} | ${h.trades} | ${pct(h.totalReturn)} | $verdict |"
}

const val HEADER = "| Strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |\n|---|---|---|---|---|---|---|---|---|---|---|"

fun main(args: Array<String>) {
    val symbols = (args.getOrNull(0) ?: "BTCUSDT,ETHUSDT").split(",")
    val intervals = (args.getOrNull(1) ?: "4h,1h").split(",")
    val outFile = args.getOrNull(2) ?: "report.md"
    val base = System.getenv("BASE_URL") ?: "https://data.binance.vision"
    val start = YearMonth.parse(System.getenv("START_YM") ?: "2017-08")
    val end = YearMonth.parse(System.getenv("END_YM") ?: YearMonth.from(LocalDate.now()).minusMonths(1).toString())
    val cfg = BacktestConfig(initialEquity = 1000.0, riskPerTrade = 0.01, maxLeverage = 25.0, liqBuffer = 2.0, feeRate = 0.0004, slippage = 0.0002)

    val sb = StringBuilder()
    sb.appendLine("# ARC Capital: strategy search on real Binance spot data")
    sb.appendLine()
    sb.appendLine("Rules: risk 1% of equity per trade (stop distance + fees + slippage included), long and short, leverage up to 25x chosen per trade so liquidation stays at least 2x the stop distance away (size is reduced, the stop is never moved). Fee 0.04% per side, slippage 0.02%. Entry at next bar open; if stop and target are inside one bar the stop counts first.")
    sb.appendLine()
    sb.appendLine("Protocol: TRAIN = start to 2022-12-31, VALIDATION = 2023 to 2024, HOLDOUT = 2025 onward. A strategy passes screening only with: at least 100 trades, average R above 0.05 after costs, profit factor above 1.1 in BOTH train and validation, profit in at least 60% of calendar years, max drawdown 35% or less. The holdout is shown only for strategies that passed screening and is never used to choose anything.")
    sb.appendLine()

    for (interval in intervals) {
        val passedByIdPerSymbol = HashMap<String, MutableMap<String, ComboResult>>()
        for (symbol in symbols) {
            val all = ArrayList<Candle>()
            var missingMonths = 0
            var ym = start
            while (ym <= end) {
                val m = fetchMonth(base, symbol, interval, ym)
                if (m == null) missingMonths++ else all.addAll(m)
                ym = ym.plusMonths(1)
            }
            val candles = all.distinctBy { it.time }.sortedBy { it.time }
            sb.appendLine("## $symbol $interval")
            if (candles.size < 1500) { sb.appendLine("Not enough data (${candles.size} candles).\n"); continue }
            val step = intervalMs(interval)
            var gaps = 0L
            for (i in 1 until candles.size) { val d = candles[i].time - candles[i - 1].time; if (d > step) gaps += d / step - 1 }
            val years = (candles.last().time - candles.first().time) / (365.25 * 86_400_000)
            val bh = candles.last().close / candles.first().close - 1
            val yearsTxt = String.format(Locale.US, "%.1f", years)
            val gapPct = String.format(Locale.US, "%.3f", gaps * 100.0 / (candles.size + gaps))
            val takerOk = candles.any { it.takerBuyVol > 0 }
            sb.appendLine("Data: ${candles.size} candles, ${day(candles.first().time)} to ${day(candles.last().time)} ($yearsTxt years), missing bars $gaps ($gapPct%), months without file $missingMonths, taker-flow data ${if (takerOk) "present" else "absent"}. Buy and hold: ${pct(bh)}.")
            sb.appendLine()

            val res = StrategySearch.run(candles, cfg)
            val passed = res.passed.sortedByDescending { it.screenScore }
            val holdPass = passed.count { it.holdoutPass }
            sb.appendLine("Strategies tested: ${res.tested}. Passed screening: ${passed.size}. Of those, passed the holdout: $holdPass.")
            sb.appendLine()
            if (passed.isEmpty()) {
                sb.appendLine("No strategy passed screening on this market and timeframe. That is a valid result: nothing here has a proven edge after costs.")
            } else {
                sb.appendLine(HEADER)
                for (r in passed.take(10)) sb.appendLine(fmtRow(r))
                val best = res.results.filter { it.screen.trades >= 100 && it.screen.avgR > 0 }.maxByOrNull { it.screen.winRate }
                if (best != null) sb.appendLine("\nHighest win rate among strategies with positive average R and 100+ trades: ${best.id} at ${pct(best.screen.winRate)} (avg R ${num(best.screen.avgR)}).")
                for (r in passed) passedByIdPerSymbol.getOrPut(r.id) { HashMap() }[symbol] = r
            }
            sb.appendLine()
            println("done $symbol $interval: ${candles.size} candles, tested ${res.tested}, passed ${passed.size}, holdout pass $holdPass")
        }
        if (symbols.size >= 2) {
            val both = passedByIdPerSymbol.filter { it.value.size == symbols.size }.values
                .sortedByDescending { m -> m.values.minOf { it.screenScore } }
            sb.appendLine("## Robust across all of ${symbols.joinToString(", ")} ($interval)")
            if (both.isEmpty()) {
                sb.appendLine("No strategy passed screening on every symbol. Edges that exist on one coin only are more likely luck.")
            } else {
                sb.appendLine("Same strategy, same parameters, passed screening on every symbol.")
                sb.appendLine()
                for (m in both.take(10)) {
                    sb.appendLine("**${m.values.first().id}**")
                    sb.appendLine()
                    sb.appendLine("| Symbol | " + HEADER.substringAfter("| Strategy | ").substringBefore("\n"))
                    sb.appendLine("|---|" + HEADER.substringAfter("\n").removePrefix("|---|"))
                    for ((sym, r) in m) sb.appendLine("| $sym " + fmtRow(r).substringAfter(r.id + " "))
                    sb.appendLine()
                }
            }
            sb.appendLine()
        }
    }
    File(outFile).writeText(sb.toString())
    println(sb)
}
