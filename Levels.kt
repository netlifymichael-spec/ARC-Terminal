package com.arc.capital.engine

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

// ---------- extra indicators (no lookahead) ----------

fun SeriesCache.er(n: Int): DoubleArray = extra.getOrPut("er$n") {
    val out = DoubleArray(this.n) { Double.NaN }
    for (i in n until this.n) {
        var path = 0.0
        for (j in i - n + 1..i) path += abs(close[j] - close[j - 1])
        out[i] = if (path == 0.0) 0.0 else abs(close[i] - close[i - n]) / path
    }
    out
} as DoubleArray

/** Chaikin money flow: positive = closes near highs on volume (accumulation), negative = distribution. */
fun SeriesCache.cmf(n: Int): DoubleArray = extra.getOrPut("cmf$n") {
    val mfv = DoubleArray(this.n) {
        val r = high[it] - low[it]
        if (r <= 0.0) 0.0 else ((close[it] - low[it]) - (high[it] - close[it])) / r * volume[it]
    }
    val sm = Indicators.sma(mfv, n)
    val sv = Indicators.sma(volume, n)
    DoubleArray(this.n) { if (sm[it].isNaN() || sv[it] <= 0.0) Double.NaN else sm[it] / sv[it] }
} as DoubleArray

fun SeriesCache.obvSeries(): DoubleArray = extra.getOrPut("obv") {
    val out = DoubleArray(this.n)
    for (i in 1 until this.n) out[i] = out[i - 1] + (if (close[i] > close[i - 1]) volume[i] else if (close[i] < close[i - 1]) -volume[i] else 0.0)
    out
} as DoubleArray

/**
 * Confirmed swing pivots. A pivot at bar p needs n bars on each side, so it is only usable from bar p+n on.
 * lastHigh/lastLow[i] = price of the most recent pivot confirmed by bar i (NaN when none or older than maxAge bars).
 */
class Pivots(val n: Int, val isHigh: BooleanArray, val isLow: BooleanArray, val lastHigh: DoubleArray, val lastLow: DoubleArray)

fun SeriesCache.pivots(n: Int, maxAge: Int = 200): Pivots = extra.getOrPut("piv$n.$maxAge") {
    val size = this.n
    val ph = BooleanArray(size); val pl = BooleanArray(size)
    for (p in n until size - n) {
        var isH = true; var isL = true
        for (j in p - n until p) { if (high[j] >= high[p]) isH = false; if (low[j] <= low[p]) isL = false }
        for (j in p + 1..p + n) { if (high[j] > high[p]) isH = false; if (low[j] < low[p]) isL = false }
        ph[p] = isH; pl[p] = isL
    }
    val lh = DoubleArray(size) { Double.NaN }; val ll = DoubleArray(size) { Double.NaN }
    var hIdx = -1; var lIdx = -1
    for (i in 0 until size) {
        val p = i - n
        if (p >= 0 && ph[p]) hIdx = p
        if (p >= 0 && pl[p]) lIdx = p
        if (hIdx >= 0 && i - hIdx <= maxAge) lh[i] = high[hIdx]
        if (lIdx >= 0 && i - lIdx <= maxAge) ll[i] = low[lIdx]
    }
    Pivots(n, ph, pl, lh, ll)
} as Pivots

// ---------- additional triggers: levels, confluence, accumulation, psychological levels ----------

object Triggers2 {
    private const val BUF = 0.1

    /** Wick touches the last swing low/high, closes back on the right side, RSI agrees. SL beyond the level/wick. */
    fun levelBounce(sc: SeriesCache): TriggerOut {
        val atr = sc.atr(14); val pv = sc.pivots(5); val rsi = Indicators.rsi(sc.close, 14)
        val out = TriggerOut(sc.n)
        for (i in 1 until sc.n) {
            val a = atr[i]
            if (a.isNaN() || rsi[i].isNaN()) continue
            val sup = pv.lastLow[i]; val res = pv.lastHigh[i]
            if (!sup.isNaN() && sc.low[i] <= sup + 0.3 * a && sc.low[i] >= sup - 1.0 * a &&
                sc.close[i] > sup && sc.close[i] > sc.open[i] && rsi[i] < 50) {
                out.dir[i] = 1; out.stop[i] = min(sc.low[i], sup) - BUF * a
            } else if (!res.isNaN() && sc.high[i] >= res - 0.3 * a && sc.high[i] <= res + 1.0 * a &&
                sc.close[i] < res && sc.close[i] < sc.open[i] && rsi[i] > 50) {
                out.dir[i] = -1; out.stop[i] = max(sc.high[i], res) + BUF * a
            }
        }
        return out
    }

    /** Break of the last swing high/low with a decisive candle, then entry on the retest of the broken level. */
    fun breakoutRetest(sc: SeriesCache): TriggerOut {
        val pv = sc.pivots(5)
        return Triggers.zoneRetest(sc, 30,
            { i, a ->
                val res = if (i >= 1) pv.lastHigh[i - 1] else Double.NaN
                if (!res.isNaN() && sc.close[i - 1] <= res && sc.close[i] > res && (sc.close[i] - sc.open[i]) > 0.3 * a)
                    Triggers.Zone(res - 0.3 * a, res + 0.3 * a, i) else null
            },
            { i, a ->
                val sup = if (i >= 1) pv.lastLow[i - 1] else Double.NaN
                if (!sup.isNaN() && sc.close[i - 1] >= sup && sc.close[i] < sup && (sc.open[i] - sc.close[i]) > 0.3 * a)
                    Triggers.Zone(sup - 0.3 * a, sup + 0.3 * a, i) else null
            })
    }

    /** RSI was stretched in the last 5 bars and is turning, MACD histogram turns the same way, candle confirms. */
    fun rsiMacdReversal(sc: SeriesCache, mode: StopMode): TriggerOut {
        val rsi = Indicators.rsi(sc.close, 14)
        val h = Indicators.macd(sc.close).hist
        val d = IntArray(sc.n)
        for (i in 6 until sc.n) {
            var mn = Double.POSITIVE_INFINITY; var mx = Double.NEGATIVE_INFINITY
            for (j in i - 5 until i) { if (!rsi[j].isNaN()) { mn = min(mn, rsi[j]); mx = max(mx, rsi[j]) } }
            if (mn < 35 && rsi[i] > rsi[i - 1] && h[i] > h[i - 1] && h[i - 1] < 0 && sc.close[i] > sc.open[i]) d[i] = 1
            else if (mx > 65 && rsi[i] < rsi[i - 1] && h[i] < h[i - 1] && h[i - 1] > 0 && sc.close[i] < sc.open[i]) d[i] = -1
        }
        return Triggers.withStop(sc, d, mode)
    }

    /** Regular RSI divergence between the last two confirmed swing points. Fires when the second pivot is confirmed. */
    fun rsiDivergence(sc: SeriesCache): TriggerOut {
        val pv = sc.pivots(5); val rsi = Indicators.rsi(sc.close, 14); val atr = sc.atr(14)
        val out = TriggerOut(sc.n)
        var lastL = -1; var lastH = -1
        for (i in 0 until sc.n) {
            val p = i - 5
            if (p < 0) continue
            val a = atr[i]
            if (pv.isLow[p]) {
                if (lastL >= 0 && p - lastL <= 60 && sc.low[p] < sc.low[lastL] && !rsi[p].isNaN() && !rsi[lastL].isNaN() &&
                    rsi[p] > rsi[lastL] && rsi[lastL] < 45 && !a.isNaN()) { out.dir[i] = 1; out.stop[i] = sc.low[p] - BUF * a }
                lastL = p
            }
            if (pv.isHigh[p]) {
                if (out.dir[i] == 0 && lastH >= 0 && p - lastH <= 60 && sc.high[p] > sc.high[lastH] && !rsi[p].isNaN() && !rsi[lastH].isNaN() &&
                    rsi[p] < rsi[lastH] && rsi[lastH] > 55 && !a.isNaN()) { out.dir[i] = -1; out.stop[i] = sc.high[p] + BUF * a }
                lastH = p
            }
        }
        return out
    }

    /** Bollinger squeeze (bands narrow versus their 100-bar average) followed by a close outside the band on volume. */
    fun squeezeBreakout(sc: SeriesCache, mode: StopMode): TriggerOut {
        val bb = Indicators.bollinger(sc.close, 20, 2.0)
        val bw = DoubleArray(sc.n) { if (bb.mid[it].isNaN()) Double.NaN else (bb.upper[it] - bb.lower[it]) / bb.mid[it] }
        val bwAvg = sc.smaOf(bw, 100, "bbw")
        val vs = sc.smaOf(sc.volume, 20, "vol")
        val d = IntArray(sc.n)
        for (i in 101 until sc.n) {
            if (bw[i - 1].isNaN() || bwAvg[i - 1].isNaN() || vs[i].isNaN()) continue
            if (bw[i - 1] < 0.75 * bwAvg[i - 1] && sc.volume[i] > 1.3 * vs[i]) {
                if (sc.close[i] > bb.upper[i]) d[i] = 1 else if (sc.close[i] < bb.lower[i]) d[i] = -1
            }
        }
        return Triggers.withStop(sc, d, mode)
    }

    /**
     * Sideways market (low efficiency ratio) with money flow leaning one way, then a volume breakout of the 20-bar range.
     * Accumulation (CMF > 0) breaks up, distribution (CMF < 0) breaks down. Stop on the other side of the range.
     */
    fun accumulationBreakout(sc: SeriesCache): TriggerOut {
        val er = sc.er(30); val cmf = sc.cmf(20); val atr = sc.atr(14)
        val dh = Indicators.donchianHigh(sc.high, 20); val dl = Indicators.donchianLow(sc.low, 20)
        val vs = sc.smaOf(sc.volume, 20, "vol")
        val out = TriggerOut(sc.n)
        for (i in 31 until sc.n) {
            val a = atr[i]
            if (a.isNaN() || er[i - 1].isNaN() || cmf[i - 1].isNaN() || vs[i].isNaN() || dh[i].isNaN()) continue
            if (er[i - 1] >= 0.25 || sc.volume[i] <= 1.5 * vs[i]) continue
            if (cmf[i - 1] > 0.05 && sc.close[i - 1] <= dh[i - 1] && sc.close[i] > dh[i]) { out.dir[i] = 1; out.stop[i] = dl[i] - BUF * a }
            else if (cmf[i - 1] < -0.05 && sc.close[i - 1] >= dl[i - 1] && sc.close[i] < dl[i]) { out.dir[i] = -1; out.stop[i] = dh[i] + BUF * a }
        }
        return out
    }

    fun roundStep(price: Double): Double = 10.0.pow(floor(log10(price)) - 1)

    /** Wick pokes through a round (psychological) level and the candle closes back, rejection wick dominant. */
    fun psychReject(sc: SeriesCache): TriggerOut {
        val atr = sc.atr(14)
        val out = TriggerOut(sc.n)
        for (i in 3 until sc.n) {
            val a = atr[i]
            if (a.isNaN() || sc.close[i] <= 0) continue
            val step = roundStep(sc.close[i])
            val range = sc.high[i] - sc.low[i]
            if (range <= 0.0) continue
            val up = floor(sc.high[i] / step) * step
            val dn = Math.ceil(sc.low[i] / step) * step
            val upperWick = sc.high[i] - max(sc.open[i], sc.close[i])
            val lowerWick = min(sc.open[i], sc.close[i]) - sc.low[i]
            val prevHighBelow = (1..3).all { sc.high[i - it] < up }
            val prevLowAbove = (1..3).all { sc.low[i - it] > dn }
            if (sc.high[i] > up && sc.close[i] < up && sc.close[i] < sc.open[i] && sc.high[i] - up < 0.5 * a &&
                upperWick > 0.5 * range && prevHighBelow) { out.dir[i] = -1; out.stop[i] = sc.high[i] + BUF * a }
            else if (sc.low[i] < dn && sc.close[i] > dn && sc.close[i] > sc.open[i] && dn - sc.low[i] < 0.5 * a &&
                lowerWick > 0.5 * range && prevLowAbove) { out.dir[i] = 1; out.stop[i] = sc.low[i] - BUF * a }
        }
        return out
    }

    fun all(): List<TriggerDef> {
        val list = ArrayList<TriggerDef>()
        list += TriggerDef("Level bounce S/R [SL level/wick]") { levelBounce(it) }
        list += TriggerDef("Breakout + retest S/R [SL zone/wick]") { breakoutRetest(it) }
        list += TriggerDef("RSI divergence [SL pivot wick]") { rsiDivergence(it) }
        list += TriggerDef("Accumulation/distribution breakout [SL range]") { accumulationBreakout(it) }
        list += TriggerDef("Psych level reject [SL wick]") { psychReject(it) }
        for (m in StopMode.values()) {
            val tag = if (m == StopMode.ATR2) "SL 2ATR" else "SL wick"
            list += TriggerDef("RSI+MACD reversal [$tag]") { rsiMacdReversal(it, m) }
            list += TriggerDef("BB squeeze breakout [$tag]") { squeezeBreakout(it, m) }
        }
        return list
    }
}

object Filters2 {
    private fun both(n: Int, f: (Int) -> Boolean): FilterArrays { val a = BooleanArray(n) { f(it) }; return FilterArrays(a, a) }

    /** Sideways: price travels little relative to the path it takes (efficiency ratio under 0.3). */
    val range = FilterDef("range") { sc -> val e = sc.er(30); both(sc.n) { !e[it].isNaN() && e[it] < 0.3 } }

    val accum = FilterDef("accum") { sc ->
        val c = sc.cmf(20)
        FilterArrays(BooleanArray(sc.n) { !c[it].isNaN() && c[it] > 0.0 }, BooleanArray(sc.n) { !c[it].isNaN() && c[it] < 0.0 })
    }

    val obv = FilterDef("obv") { sc ->
        val o = sc.obvSeries(); val m = sc.smaOf(o, 50, "obv")
        FilterArrays(BooleanArray(sc.n) { !m[it].isNaN() && o[it] > m[it] }, BooleanArray(sc.n) { !m[it].isNaN() && o[it] < m[it] })
    }

    /** Price within 1.5 ATR of the last confirmed support (longs) or resistance (shorts). */
    val sr = FilterDef("sr") { sc ->
        val pv = sc.pivots(5); val a = sc.atr(14)
        FilterArrays(
            BooleanArray(sc.n) { !pv.lastLow[it].isNaN() && !a[it].isNaN() && sc.close[it] >= pv.lastLow[it] - 0.5 * a[it] && sc.close[it] - pv.lastLow[it] <= 1.5 * a[it] },
            BooleanArray(sc.n) { !pv.lastHigh[it].isNaN() && !a[it].isNaN() && sc.close[it] <= pv.lastHigh[it] + 0.5 * a[it] && pv.lastHigh[it] - sc.close[it] <= 1.5 * a[it] })
    }

    /** RSI stretched against the trade direction (pullback / oversold for longs, overbought for shorts). */
    val stretch = FilterDef("stretch") { sc ->
        val r = Indicators.rsi(sc.close, 14)
        FilterArrays(BooleanArray(sc.n) { !r[it].isNaN() && r[it] < 40 }, BooleanArray(sc.n) { !r[it].isNaN() && r[it] > 60 })
    }

    val all = listOf(range, accum, obv, sr, stretch)

    val sets: List<Pair<String, List<String>>> = listOf(
        "range" to listOf("range"),
        "range+accum" to listOf("range", "accum"),
        "accum" to listOf("accum"),
        "trend+accum" to listOf("trend", "accum"),
        "trend+obv" to listOf("trend", "obv"),
        "sr" to listOf("sr"),
        "stretch" to listOf("stretch"),
        "trend+stretch" to listOf("trend", "stretch"),
        "range+stretch" to listOf("range", "stretch"),
        "sr+stretch" to listOf("sr", "stretch")
    )
}
