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
    return Candle(t, o, h, l, c, v)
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

fun main(args: Array<String>) {
    val symbols = (args.getOrNull(0) ?: "BTCUSDT,ETHUSDT").split(",")
    val intervals = (args.getOrNull(1) ?: "4h,1h").split(",")
    val outFile = args.getOrNull(2) ?: "report.md"
    val base = System.getenv("BASE_URL") ?: "https://data.binance.vision"
    val start = YearMonth.parse(System.getenv("START_YM") ?: "2017-08")
    val end = YearMonth.parse(System.getenv("END_YM") ?: YearMonth.from(LocalDate.now()).minusMonths(1).toString())
    val cfg = BacktestConfig(initialEquity = 1000.0, riskPerTrade = 0.01, leverage = 5.0, feeRate = 0.0004, slippage = 0.0002)

    val sb = StringBuilder()
    sb.appendLine("# ARC Capital engine: validation on real Binance spot data")
    sb.appendLine()
    sb.appendLine("Config: equity 1000, risk 1% per trade, leverage 5x, fee 0.04% per side, slippage 0.02%. Entry at next bar open, stop first if both hit in one bar.")
    sb.appendLine("Reliable = at least 30 trades. OOS = last 30% of history, never used to judge the in-sample part.")
    sb.appendLine()

    for (symbol in symbols) for (interval in intervals) {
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
        if (candles.size < 1000) { sb.appendLine("Not enough data (${candles.size} candles).\n"); continue }
        val step = intervalMs(interval)
        var gaps = 0L
        for (i in 1 until candles.size) { val d = candles[i].time - candles[i - 1].time; if (d > step) gaps += d / step - 1 }
        val years = (candles.last().time - candles.first().time) / (365.25 * 86_400_000)
        val bh = candles.last().close / candles.first().close - 1
        val yearsTxt = String.format(Locale.US, "%.1f", years)
        val gapPct = String.format(Locale.US, "%.3f", gaps * 100.0 / (candles.size + gaps))
        sb.appendLine("Data: ${candles.size} candles, ${day(candles.first().time)} to ${day(candles.last().time)} ($yearsTxt years), missing bars $gaps ($gapPct%), months without file $missingMonths. Buy and hold: ${pct(bh)}.")
        sb.appendLine()
        sb.appendLine("| Strategy | Trades | Win | PF | Return | Max DD | Sharpe | Liq | OOS PF | OOS trades | Verdict |")
        sb.appendLine("|---|---|---|---|---|---|---|---|---|---|---|")
        for (st in Presets.all) {
            val rep = Backtester.report(candles, st, cfg)
            val m = rep.full.metrics; val o = rep.outOfSample.metrics
            val conf = SignalEngine.confidence(rep)
            sb.appendLine("| ${st.name} | ${m.trades} | ${pct(m.winRate)} | ${num(m.profitFactor)} | ${pct(m.totalReturn)} | ${pct(m.maxDrawdown)} | ${num(m.sharpe)} | ${m.liquidations} | ${num(o.profitFactor)} | ${o.trades} | $conf |")
        }
        sb.appendLine()
        println("done $symbol $interval: ${candles.size} candles")
    }
    File(outFile).writeText(sb.toString())
    println(sb)
}
