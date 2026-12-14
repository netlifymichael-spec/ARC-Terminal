import com.arc.capital.engine.*
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

fun check(cond: Boolean, msg: String) { if (!cond) { println("FAIL: $msg"); kotlin.system.exitProcess(1) } else println("ok   $msg") }

fun synth(n: Int, seed: Int, stepMs: Long = 4 * 3600_000L): List<Candle> {
    val r = Random(seed)
    var price = 100.0
    var drift = 0.0
    val out = ArrayList<Candle>()
    var t = 1_500_000_000_000L
    for (i in 0 until n) {
        if (i % 400 == 0) drift = (r.nextDouble() - 0.45) * 0.0012
        val ret = drift + (r.nextDouble() - 0.5) * 0.02
        val o = price
        val c = o * exp(ret)
        val h = max(o, c) * (1 + r.nextDouble() * 0.005)
        val l = min(o, c) * (1 - r.nextDouble() * 0.005)
        out.add(Candle(t, o, h, l, c, 100 + r.nextDouble() * 50))
        price = c
        t += stepMs
    }
    return out
}

fun main() {
    // indicator sanity
    val s = Indicators.sma(doubleArrayOf(1.0, 2.0, 3.0, 4.0, 5.0), 3)
    check(s[0].isNaN() && s[1].isNaN() && s[2] == 2.0 && s[3] == 3.0 && s[4] == 4.0, "SMA known values")
    val e = Indicators.ema(DoubleArray(50) { 7.0 }, 10)
    check(e.drop(9).all { abs(it - 7.0) < 1e-12 }, "EMA of constant is constant")
    val up = Indicators.rsi(DoubleArray(60) { it + 1.0 }, 14)
    check(abs(up[59] - 100.0) < 1e-9, "RSI rising series = 100")
    val flat = Indicators.rsi(DoubleArray(60) { 5.0 }, 14)
    check(abs(flat[59] - 50.0) < 1e-9, "RSI flat series = 50")

    val candles = synth(21900, 7) // ~10 years of 4h bars
    val atr = Indicators.atr(candles.map { it.high }.toDoubleArray(), candles.map { it.low }.toDoubleArray(), candles.map { it.close }.toDoubleArray(), 14)
    check(atr.drop(14).all { it > 0 && !it.isNaN() }, "ATR positive")
    val bb = Indicators.bollinger(candles.map { it.close }.toDoubleArray())
    check((20 until candles.size).all { bb.upper[it] >= bb.mid[it] && bb.mid[it] >= bb.lower[it] }, "Bollinger ordering")

    // no-lookahead: signals on truncated data must equal the prefix of signals on full data
    for (st in Presets.all) {
        val full = SeriesCache(candles).signals(st)
        val k = 12000
        val part = SeriesCache(candles.subList(0, k)).signals(st)
        var same = true
        for (i in 0 until k) if (full[i] != part[i]) { same = false; break }
        check(same, "no lookahead: ${st.name}")
    }

    val cfg = BacktestConfig(initialEquity = 1000.0, riskPerTrade = 0.01, leverage = 5.0)
    println()
    println("%-26s %6s %6s %6s %8s %7s %6s %5s".format("strategy", "trades", "win%", "PF", "return%", "maxDD%", "sharpe", "liq"))
    for (st in Presets.all) {
        val rep = Backtester.report(candles, st, cfg)
        val m = rep.full.metrics
        val o = rep.outOfSample.metrics
        println("%-26s %6d %6.1f %6.2f %8.1f %7.1f %6.2f %5d | OOS PF %.2f trades %d".format(
            st.name, m.trades, m.winRate * 100, m.profitFactor, m.totalReturn * 100, m.maxDrawdown * 100, m.sharpe, m.liquidations, o.profitFactor, o.trades))
        check(rep.full.equity.all { !it.isNaN() && it >= 0.0 }, "equity valid: ${st.name}")
        check(rep.full.trades.all { it.entryIdx == it.signalIdx + 1 }, "entry is next bar: ${st.name}")
        check(rep.full.trades.all { it.exitIdx >= it.entryIdx }, "exit after entry: ${st.name}")
        // R accounting: a clean target hit must be about +targetR minus fees
        val tgt = rep.full.trades.filter { it.reason == ExitReason.TARGET }
        if (tgt.isNotEmpty()) check(tgt.all { it.rMultiple > 0 && it.rMultiple < st.targetR + 0.05 }, "target R sane: ${st.name}")
        val stp = rep.full.trades.filter { it.reason == ExitReason.STOP }
        if (stp.isNotEmpty()) check(stp.all { it.rMultiple < 0 && it.rMultiple > -1.6 }, "stop R sane: ${st.name}")
    }

    // liquidation: 50x leverage with a wide stop must liquidate before the stop
    val wide = Presets.emaTrend.copy(name = "wide", stopAtrMult = 8.0)
    val liq = Backtester.run(candles, wide, cfg.copy(leverage = 50.0))
    check(liq.metrics.liquidations > 0, "liquidation triggers with 50x and wide stop")

    // signal on last closed candle
    val rep = Backtester.report(candles, Presets.donchianBreakout, cfg)
    var found = 0
    for (cut in 5000 until 21900 step 37) {
        val sig = SignalEngine.evaluate("TESTUSDT", candles.subList(0, cut), Presets.donchianBreakout, rep, cfg)
        if (sig != null) {
            found++
            val ok = if (sig.side == Side.LONG) sig.stop < sig.entry && sig.target > sig.entry else sig.stop > sig.entry && sig.target < sig.entry
            if (!ok) { println("FAIL: signal geometry"); kotlin.system.exitProcess(1) }
            val rr = abs(sig.target - sig.entry) / abs(sig.entry - sig.stop)
            if (abs(rr - sig.riskReward) > 1e-9) { println("FAIL: RR mismatch"); kotlin.system.exitProcess(1) }
        }
    }
    check(found > 0, "signals generated with valid stop/target geometry ($found found)")
    println("\nALL TESTS PASSED")
}
