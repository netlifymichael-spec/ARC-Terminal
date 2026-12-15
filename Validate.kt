import com.arc.capital.engine.*
import java.io.File
import java.io.FileNotFoundException
import java.net.URL
import java.time.LocalDate
import java.time.YearMonth
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import java.util.concurrent.Callable
import java.util.concurrent.Executors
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


fun fetchFundingMonth(base: String, symbol: String, ym: YearMonth): List<Pair<Long, Double>>? {
    val url = "$base/data/futures/um/monthly/fundingRate/$symbol/$symbol-fundingRate-$ym.zip"
    repeat(3) { attempt ->
        try {
            URL(url).openStream().use { ins ->
                ZipInputStream(ins).use { z ->
                    z.nextEntry ?: return null
                    return z.bufferedReader().readLines().mapNotNull { line ->
                        val p = line.split(",")
                        var t = p.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
                        if (t > 100_000_000_000_000L) t /= 1000
                        val r = p.getOrNull(2)?.toDoubleOrNull() ?: return@mapNotNull null
                        t to r
                    }
                }
            }
        } catch (e: FileNotFoundException) { return null
        } catch (e: Exception) { if (attempt == 2) return null; Thread.sleep(1500) }
    }
    return null
}

fun <T> parallelMonths(start: YearMonth, end: YearMonth, f: (YearMonth) -> T): List<T> {
    val months = ArrayList<YearMonth>(); var ym = start
    while (ym <= end) { months.add(ym); ym = ym.plusMonths(1) }
    val pool = Executors.newFixedThreadPool(8)
    try { return months.map { m -> pool.submit(Callable { f(m) }) }.map { it.get() } } finally { pool.shutdown() }
}

fun loadFunding(base: String, symbol: String, end: YearMonth): FundingSeries {
    val rows = parallelMonths(YearMonth.of(2019, 9), end) { fetchFundingMonth(base, symbol, it) }
        .filterNotNull().flatten().distinctBy { it.first }.sortedBy { it.first }
    return FundingSeries(LongArray(rows.size) { rows[it].first }, DoubleArray(rows.size) { rows[it].second })
}

fun loadCandles(base: String, symbol: String, interval: String, start: YearMonth, end: YearMonth): Pair<List<Candle>, Int> {
    val parts = parallelMonths(start, end) { fetchMonth(base, symbol, interval, it) }
    val missing = parts.count { it == null }
    return parts.filterNotNull().flatten().distinctBy { it.time }.sortedBy { it.time } to missing
}

fun tick(sym: String) = sym.removeSuffix("USDT")

fun metricsRow(label: String, r: ComboResult): String {
    val s = r.screen; val h = r.holdout
    return "| $label | ${s.trades} | ${pct(s.winRate)} | ${num(s.avgR)} | ${num(r.train.profitFactor)}/${num(r.validation.profitFactor)} | ${r.yearsPositive}/${r.yearsTotal} | ${pct(s.maxDrawdown)} | ${num(h.profitFactor)} | ${h.trades} | ${pct(h.totalReturn)} | ${if (r.holdoutPass) "PASS" else "FAIL"} |"
}

const val COLS = "| Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |\n|---|---|---|---|---|---|---|---|---|---|---|"

fun main(args: Array<String>) {
    val symbols = (args.getOrNull(0) ?: "BTCUSDT,ETHUSDT,BNBUSDT,XRPUSDT,ADAUSDT,LTCUSDT,TRXUSDT,LINKUSDT,DOGEUSDT,SOLUSDT,AVAXUSDT").split(",")
    val intervals = (args.getOrNull(1) ?: "4h,1h").split(",")
    val outFile = args.getOrNull(2) ?: "report.md"
    val base = System.getenv("BASE_URL") ?: "https://data.binance.vision"
    val start = YearMonth.parse(System.getenv("START_YM") ?: "2017-08")
    val end = YearMonth.parse(System.getenv("END_YM") ?: YearMonth.from(LocalDate.now()).minusMonths(1).toString())
    val useFunding = (System.getenv("FUNDING") ?: "true") == "true"
    val fee = System.getenv("FEE")?.toDoubleOrNull() ?: 0.0005
    val slip = System.getenv("SLIPPAGE")?.toDoubleOrNull() ?: 0.0002
    val cfg = BacktestConfig(initialEquity = 1000.0, riskPerTrade = 0.01, maxLeverage = 25.0, liqBuffer = 2.0, feeRate = fee, slippage = slip)
    val customFile = File(System.getenv("CUSTOM_FILE") ?: "my_strategies.txt")
    val stage = System.getenv("STAGE") ?: "1"
    val custom = if (customFile.exists()) CustomStrategies.parse(customFile.readText()) else emptyList()

    val sb = StringBuilder()
    sb.appendLine("# ARC Capital: strategy search ${if (stage == "2") "stage 2 (confluence + partial exits)" else "stage 1"} on real Binance data")
    if (stage == "2") { sb.appendLine(); sb.appendLine("Stage 2 note: the families tested here (volume surge, Donchian, accumulation breakout, EMA, BB squeeze, MACD) were chosen from stage-1 breadth on TRAIN and VALIDATION. The 2025+ holdout was glanced at once in stage 1, so it is no longer fully untouched. The real final test is forward tracking of live signals. Stage-2 luck calibration on zero-edge random coins: 952 tests per coin, 0 to 17 lucky passes per coin, and never a strategy passing on 3 or more of 10 coins. Win rate here counts a trade as a win when net profit is positive, so with the half-at-1R exit a trade that hits +1R and then returns to break-even still counts as a win; read Avg R next to Win.") }
    sb.appendLine()
    sb.appendLine("Rules: risk 1% of equity per trade (stop distance + fees + slippage included), long and short, leverage up to 25x chosen per trade so liquidation stays at least 2x the stop distance away. Fee ${String.format(Locale.US, "%.3f", fee * 100)}% per side, slippage ${String.format(Locale.US, "%.3f", slip * 100)}%, funding ${if (useFunding) "from real Binance funding history (0.01% per 8h baseline before it exists)" else "off"}. Entry at next bar open; if stop and target are inside one bar the stop counts first.")
    sb.appendLine()
    sb.appendLine("Protocol: TRAIN = start to 2022-12-31, VALIDATION = 2023 to 2024, HOLDOUT = 2025 onward. Screening needs: 100+ trades, average R above 0.10 after costs, profit factor above 1.2 in BOTH train and validation, profit in 70%+ of calendar years, max drawdown 30% or less. Holdout is shown for strategies that passed screening and never used to choose anything. Breadth = on how many different coins the same strategy passed.")
    sb.appendLine()
    sb.appendLine("Luck calibration (zero-edge random coins, same ~1,560 tests per coin): 3 to 25 strategies per coin passed screening by pure luck (about 13 on average), but no strategy ever passed on 3 or more of 10 random coins. So a pass on one coin means little. Breadth of 4 or more coins is marked CREDIBLE below. Real coins move together, so even that is not proof.")
    sb.appendLine()

    val fundingBySymbol = HashMap<String, FundingSeries>()
    if (useFunding) for (sym in symbols) { fundingBySymbol[sym] = loadFunding(base, sym, end); println("funding $sym: ${fundingBySymbol[sym]!!.times.size} records") }

    for (interval in intervals) {
        val outputs = LinkedHashMap<String, SearchOutput>()
        val coverage = ArrayList<String>()
        val candlesBySymbol = HashMap<String, List<Candle>>()
        var eligible = 0
        for (symbol in symbols) {
            val (candles, missing) = loadCandles(base, symbol, interval, start, end)
            if (candles.size < 1500) { coverage.add("| ${tick(symbol)} | not enough data | | | | |"); continue }
            val step = intervalMs(interval)
            var gaps = 0L
            for (i in 1 until candles.size) { val d = candles[i].time - candles[i - 1].time; if (d > step) gaps += d / step - 1 }
            val years = (candles.last().time - candles.first().time) / (365.25 * 86_400_000)
            val bh = candles.last().close / candles.first().close - 1
            coverage.add("| ${tick(symbol)} | ${day(candles.first().time)} | ${String.format(Locale.US, "%.1f", years)} | ${candles.size} | $gaps | ${pct(bh)} |")
            if (years >= 5.5) eligible++
            candlesBySymbol[symbol] = candles
            val res = if (stage == "2")
                StrategySearch.run(candles, cfg, fundingBySymbol[symbol], { sc, f -> Stage2.forEachSet(sc, f) }, listOf(ExitMode.FIXED, ExitMode.PARTIAL_BE))
            else StrategySearch.run(candles, cfg, fundingBySymbol[symbol])
            outputs[symbol] = res
            println("done $symbol $interval: ${candles.size} candles, tested ${res.tested}, passed ${res.passed.size}, holdout pass ${res.passed.count { it.holdoutPass }}")
        }
        sb.appendLine("## $interval")
        sb.appendLine()
        sb.appendLine("| Coin | First candle | Years | Candles | Missing bars | Buy and hold |")
        sb.appendLine("|---|---|---|---|---|---|")
        coverage.forEach { sb.appendLine(it) }
        sb.appendLine()
        sb.appendLine("Strategies tested per coin: ${outputs.values.firstOrNull()?.tested ?: 0}. Coins with 5.5+ years of data (breadth denominator): $eligible.")
        sb.appendLine()
        for ((sym, o) in outputs) sb.appendLine("- ${tick(sym)}: passed screening ${o.passed.size}, of those holdout PASS ${o.passed.count { it.holdoutPass }}")
        sb.appendLine()

        // breadth across coins
        val byId = HashMap<String, MutableMap<String, ComboResult>>()
        for ((sym, o) in outputs) for (r in o.passed) byId.getOrPut(r.id) { HashMap() }[sym] = r
        val ranked = byId.entries.sortedWith(compareByDescending<Map.Entry<String, MutableMap<String, ComboResult>>> { it.value.size }
            .thenByDescending { e -> e.value.values.map { it.screenScore }.average() })
        sb.appendLine("### Strategies that passed screening on the most coins ($interval)")
        if (ranked.isEmpty()) {
            sb.appendLine("No strategy passed screening on any coin. Nothing here has a proven edge after costs.")
        } else {
            sb.appendLine("| Strategy | Credible | Coins passed | Holdout pass | Avg win | Avg R | Avg trades | Avg max DD | Coins (+ holdout pass, - holdout fail) |")
            sb.appendLine("|---|---|---|---|---|---|---|---|---|")
            for (e in ranked.take(15)) {
                val v = e.value.values
                val coins = e.value.entries.joinToString(" ") { tick(it.key) + (if (it.value.holdoutPass) "+" else "-") }
                sb.appendLine("| ${e.key.replace("|", "/")} | ${if (v.size >= 4) "YES" else "no"} | ${v.size} of $eligible | ${v.count { it.holdoutPass }} | ${pct(v.map { it.screen.winRate }.average())} | ${num(v.map { it.screen.avgR }.average())} | ${v.map { it.screen.trades }.average().toInt()} | ${pct(v.map { it.screen.maxDrawdown }.average())} | $coins |")
            }
            sb.appendLine()
            val top = ranked.take(3)
            for (e in top) {
                sb.appendLine("**${e.key.replace("|", "/")}**, per coin")
                sb.appendLine()
                sb.appendLine("| Coin $COLS".replace("| Trades", "| Trades"))
                for ((sym, r) in e.value) sb.appendLine(metricsRow(tick(sym), r))
                sb.appendLine()
            }
        }
        // best win rates with positive edge
        sb.appendLine("### Highest win rates with positive edge ($interval)")
        sb.appendLine("Strategies passing screening, sorted by win rate, best 8 across all coins.")
        sb.appendLine()
        val allPassed = outputs.flatMap { (sym, o) -> o.passed.map { sym to it } }.sortedByDescending { it.second.screen.winRate }.take(8)
        if (allPassed.isEmpty()) sb.appendLine("None.") else {
            sb.appendLine("| Coin / strategy $COLS")
            for ((sym, r) in allPassed) sb.appendLine(metricsRow(tick(sym) + " " + r.id.replace("|", "/"), r))
        }
        sb.appendLine()

        // custom strategies
        if (custom.isNotEmpty()) {
            sb.appendLine("### Your own strategies ($interval)")
            sb.appendLine("Shown for every coin, pass or fail. PASS/FAIL in the last column is the holdout (2025 onward).")
            sb.appendLine()
            for (cs in custom) {
                sb.appendLine("**${cs.name}** (stop: ${if (cs.structStop) "wick" else if (cs.pctStop > 0) "${cs.pctStop * 100}%" else "${cs.atrMult} ATR"}, target ${cs.targetR}R)")
                sb.appendLine()
                sb.appendLine("| Coin $COLS")
                var passedCoins = 0
                for ((sym, candles) in candlesBySymbol) {
                    val sc = SeriesCache(candles)
                    val setups = CustomStrategies.setups(sc, cs)
                    val i1 = StrategySearch.firstIndexAtOrAfter(candles, Cutoffs.TRAIN_END)
                    val i2 = StrategySearch.firstIndexAtOrAfter(candles, Cutoffs.VALIDATION_END)
                    val f = fundingBySymbol[sym]
                    val screen = Backtester.runRange(candles, setups, cs.targetR, cfg, 0, i2, f)
                    val years = Backtester.yearlyR(screen.trades)
                    val tr = Backtester.runRange(candles, setups, cs.targetR, cfg, 0, i1, f).metrics
                    val va = Backtester.runRange(candles, setups, cs.targetR, cfg, i1, i2, f).metrics
                    val ho = Backtester.runRange(candles, setups, cs.targetR, cfg, i2, candles.size, f).metrics
                    val ok = StrategySearch.passesScreen(screen.metrics, tr, va, years.values.count { it > 0 }, years.size)
                    if (ok) passedCoins++
                    val r = ComboResult(cs.name, "custom", cs.targetR, screen.metrics, tr, va, ho, years.values.count { it > 0 }, years.size, years.values.minOrNull() ?: 0.0, ok)
                    sb.appendLine(metricsRow(tick(sym) + (if (ok) " (screen pass)" else ""), r))
                }
                sb.appendLine()
                sb.appendLine("Screening passed on $passedCoins of ${candlesBySymbol.size} coins.")
                sb.appendLine()
            }
        }
    }
    File(outFile).writeText(sb.toString())
    println("report written: ${sb.length} chars")
}
