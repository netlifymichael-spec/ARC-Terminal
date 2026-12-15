package com.arc.capital.engine

import kotlin.math.max
import kotlin.math.min

/** Entry events. dir: +1 long, -1 short, 0 none. stop: absolute stop price for the signal bar (NaN when none). */
class TriggerOut(val dir: IntArray, val stop: DoubleArray) {
    constructor(n: Int) : this(IntArray(n), DoubleArray(n) { Double.NaN })
}

enum class StopMode { ATR2, STRUCT }

class TriggerDef(val name: String, val build: (SeriesCache) -> TriggerOut)
class FilterArrays(val longOk: BooleanArray, val shortOk: BooleanArray)
class FilterDef(val name: String, val build: (SeriesCache) -> FilterArrays?)
class SetupSet(val trigger: String, val filters: String, val setups: Array<Setup?>)

/** Every value at bar i uses data up to and including bar i only. */
object Triggers {
    private const val BUF = 0.1

    /** Stop from structure: lowest low / highest high of the last 5 bars, a small ATR buffer beyond the wick. */
    fun withStop(sc: SeriesCache, dirs: IntArray, mode: StopMode): TriggerOut {
        val atr = sc.atr(14)
        val out = TriggerOut(sc.n)
        for (i in 1 until sc.n) {
            val d = dirs[i]
            val a = atr[i]
            if (d == 0 || a.isNaN()) continue
            val stop: Double = if (d == 1) {
                if (mode == StopMode.ATR2) sc.close[i] - 2 * a
                else { var m = Double.POSITIVE_INFINITY; for (j in max(0, i - 4)..i) m = min(m, sc.low[j]); m - BUF * a }
            } else {
                if (mode == StopMode.ATR2) sc.close[i] + 2 * a
                else { var m = Double.NEGATIVE_INFINITY; for (j in max(0, i - 4)..i) m = max(m, sc.high[j]); m + BUF * a }
            }
            out.dir[i] = d; out.stop[i] = stop
        }
        return out
    }

    private fun crossDirs(sc: SeriesCache, up: (Int) -> Boolean, down: (Int) -> Boolean): IntArray {
        val d = IntArray(sc.n)
        for (i in 1 until sc.n) d[i] = if (up(i)) 1 else if (down(i)) -1 else 0
        return d
    }

    private fun crossAbove(a: DoubleArray, b: DoubleArray, i: Int) =
        !a[i].isNaN() && !b[i].isNaN() && !a[i - 1].isNaN() && !b[i - 1].isNaN() && a[i - 1] <= b[i - 1] && a[i] > b[i]

    private fun crossBelow(a: DoubleArray, b: DoubleArray, i: Int) =
        !a[i].isNaN() && !b[i].isNaN() && !a[i - 1].isNaN() && !b[i - 1].isNaN() && a[i - 1] >= b[i - 1] && a[i] < b[i]

    fun bbBounce(sc: SeriesCache, mode: StopMode): TriggerOut {
        val bb = Indicators.bollinger(sc.close, 20, 2.0)
        return withStop(sc, crossDirs(sc, { crossAbove(sc.close, bb.lower, it) }, { crossBelow(sc.close, bb.upper, it) }), mode)
    }

    fun emaCross(sc: SeriesCache, fast: Int, slow: Int, mode: StopMode): TriggerOut {
        val f = sc.ema(fast); val s = sc.ema(slow)
        return withStop(sc, crossDirs(sc, { crossAbove(f, s, it) }, { crossBelow(f, s, it) }), mode)
    }

    fun macdCross(sc: SeriesCache, mode: StopMode): TriggerOut {
        val m = Indicators.macd(sc.close)
        return withStop(sc, crossDirs(sc, { crossAbove(m.macd, m.signal, it) }, { crossBelow(m.macd, m.signal, it) }), mode)
    }

    fun donchian(sc: SeriesCache, n: Int, mode: StopMode): TriggerOut {
        val hi = Indicators.donchianHigh(sc.high, n)
        val lo = Indicators.donchianLow(sc.low, n)
        return withStop(sc, crossDirs(sc, { crossAbove(sc.close, hi, it) }, { crossBelow(sc.close, lo, it) }), mode)
    }

    fun rsiReversal(sc: SeriesCache, mode: StopMode): TriggerOut {
        val r = Indicators.rsi(sc.close, 14)
        val lo = DoubleArray(sc.n) { 30.0 }; val hi = DoubleArray(sc.n) { 70.0 }
        return withStop(sc, crossDirs(sc, { crossAbove(r, lo, it) }, { crossBelow(r, hi, it) }), mode)
    }

    /** Volume (and trade-count, when available) surge with a decisive close near the candle extreme. */
    fun volumeSurge(sc: SeriesCache, mode: StopMode): TriggerOut {
        val vs = sc.smaOf(sc.volume, 20, "vol")
        val ts = sc.smaOf(sc.trades, 20, "trades")
        val hasTrades = sc.trades.any { it > 0 }
        val d = IntArray(sc.n)
        for (i in 20 until sc.n) {
            val range = sc.high[i] - sc.low[i]
            if (vs[i].isNaN() || range <= 0.0) continue
            val surge = sc.volume[i] > 2.0 * vs[i] && (!hasTrades || (!ts[i].isNaN() && sc.trades[i] > 1.8 * ts[i]))
            if (!surge) continue
            val pos = (sc.close[i] - sc.low[i]) / range
            if (sc.close[i] > sc.open[i] && pos >= 0.7) d[i] = 1
            else if (sc.close[i] < sc.open[i] && pos <= 0.3) d[i] = -1
        }
        return withStop(sc, d, mode)
    }

    /** Liquidity sweep: wick takes out the last n-bar extreme, then the candle closes back inside. Stop at the sweep wick. */
    fun sweep(sc: SeriesCache, n: Int): TriggerOut {
        val atr = sc.atr(14)
        val out = TriggerOut(sc.n)
        for (i in n until sc.n) {
            val a = atr[i]
            if (a.isNaN()) continue
            var lo = Double.POSITIVE_INFINITY; var hi = Double.NEGATIVE_INFINITY
            for (j in i - n until i) { lo = min(lo, sc.low[j]); hi = max(hi, sc.high[j]) }
            if (sc.low[i] < lo && sc.close[i] > lo && sc.close[i] > sc.open[i]) {
                out.dir[i] = 1; out.stop[i] = sc.low[i] - BUF * a
            } else if (sc.high[i] > hi && sc.close[i] < hi && sc.close[i] < sc.open[i]) {
                out.dir[i] = -1; out.stop[i] = sc.high[i] + BUF * a
            }
        }
        return out
    }

    class Zone(val bottom: Double, val top: Double, val created: Int)

    /**
     * Retest of an unmitigated zone. A zone is created on bar k and can only trigger from bar k+1 on.
     * Long: price dips into the zone (low <= top), closes bullish and not below the zone bottom. Stop below the zone/wick.
     */
    fun zoneRetest(
        sc: SeriesCache, expire: Int,
        makeBull: (Int, Double) -> Zone?, makeBear: (Int, Double) -> Zone?
    ): TriggerOut {
        val atr = sc.atr(14)
        val out = TriggerOut(sc.n)
        val bull = ArrayList<Zone>(); val bear = ArrayList<Zone>()
        for (i in 0 until sc.n) {
            val a = atr[i]
            bull.removeAll { i - it.created > expire || sc.close[i] < it.bottom }
            bear.removeAll { i - it.created > expire || sc.close[i] > it.top }
            if (!a.isNaN()) {
                val lz = if (sc.close[i] > sc.open[i]) bull.firstOrNull { sc.low[i] <= it.top } else null
                val sz = if (sc.close[i] < sc.open[i]) bear.firstOrNull { sc.high[i] >= it.bottom } else null
                if (lz != null && sz == null) {
                    out.dir[i] = 1; out.stop[i] = min(lz.bottom, sc.low[i]) - BUF * a; bull.remove(lz)
                } else if (sz != null && lz == null) {
                    out.dir[i] = -1; out.stop[i] = max(sz.top, sc.high[i]) + BUF * a; bear.remove(sz)
                }
                makeBull(i, a)?.let { bull.add(it); if (bull.size > 8) bull.removeAt(0) }
                makeBear(i, a)?.let { bear.add(it); if (bear.size > 8) bear.removeAt(0) }
            }
        }
        return out
    }

    /** Fair value gap: 3-candle imbalance after a displacement candle. Entry on the retest of the gap. */
    fun fvgRetest(sc: SeriesCache): TriggerOut = zoneRetest(sc, 40,
        { i, a ->
            if (i >= 2 && sc.low[i] > sc.high[i - 2] && (sc.close[i - 1] - sc.open[i - 1]) > 0.8 * a)
                Zone(sc.high[i - 2], sc.low[i], i) else null
        },
        { i, a ->
            if (i >= 2 && sc.high[i] < sc.low[i - 2] && (sc.open[i - 1] - sc.close[i - 1]) > 0.8 * a)
                Zone(sc.high[i], sc.low[i - 2], i) else null
        })

    /**
     * Order block: the last opposite candle (within 3 bars) before a displacement candle that breaks the
     * 10-bar structure. Entry on the retest of that candle's range.
     */
    fun orderBlockRetest(sc: SeriesCache): TriggerOut = zoneRetest(sc, 60,
        { i, a ->
            if (i < 11 || (sc.close[i] - sc.open[i]) < 1.5 * a) null else {
                var hh = Double.NEGATIVE_INFINITY
                for (j in i - 10 until i) hh = max(hh, sc.high[j])
                if (sc.close[i] <= hh) null else {
                    var z: Zone? = null
                    for (k in i - 1 downTo max(0, i - 3)) if (sc.close[k] < sc.open[k]) { z = Zone(sc.low[k], sc.high[k], i); break }
                    z
                }
            }
        },
        { i, a ->
            if (i < 11 || (sc.open[i] - sc.close[i]) < 1.5 * a) null else {
                var ll = Double.POSITIVE_INFINITY
                for (j in i - 10 until i) ll = min(ll, sc.low[j])
                if (sc.close[i] >= ll) null else {
                    var z: Zone? = null
                    for (k in i - 1 downTo max(0, i - 3)) if (sc.close[k] > sc.open[k]) { z = Zone(sc.low[k], sc.high[k], i); break }
                    z
                }
            }
        })

    fun all(): List<TriggerDef> {
        val list = ArrayList<TriggerDef>()
        for (m in StopMode.values()) {
            val tag = if (m == StopMode.ATR2) "SL 2ATR" else "SL wick"
            list += TriggerDef("BB bounce [$tag]") { bbBounce(it, m) }
            list += TriggerDef("EMA 20/50 cross [$tag]") { emaCross(it, 20, 50, m) }
            list += TriggerDef("MACD cross [$tag]") { macdCross(it, m) }
            list += TriggerDef("Donchian 20 [$tag]") { donchian(it, 20, m) }
            list += TriggerDef("Donchian 55 [$tag]") { donchian(it, 55, m) }
            list += TriggerDef("RSI 30/70 reversal [$tag]") { rsiReversal(it, m) }
            list += TriggerDef("Volume surge [$tag]") { volumeSurge(it, m) }
        }
        list += TriggerDef("Liquidity sweep 20 [SL sweep wick]") { sweep(it, 20) }
        list += TriggerDef("Liquidity sweep 50 [SL sweep wick]") { sweep(it, 50) }
        list += TriggerDef("FVG retest [SL zone/wick]") { fvgRetest(it) }
        list += TriggerDef("Order block retest [SL zone/wick]") { orderBlockRetest(it) }
        list += Triggers2.all()
        return list
    }
}

object Filters {
    private fun both(n: Int, f: (Int) -> Boolean): FilterArrays {
        val a = BooleanArray(n) { f(it) }
        return FilterArrays(a, a)
    }

    val trend = FilterDef("trend") { sc ->
        val e = sc.ema(200)
        FilterArrays(
            BooleanArray(sc.n) { !e[it].isNaN() && sc.close[it] > e[it] },
            BooleanArray(sc.n) { !e[it].isNaN() && sc.close[it] < e[it] })
    }

    /** Regime: price on the right side of EMA200 AND EMA200 itself sloping the same way over 50 bars. */
    val regime = FilterDef("regime") { sc ->
        val e = sc.ema(200)
        fun up(i: Int) = i >= 50 && !e[i].isNaN() && !e[i - 50].isNaN() && e[i] > e[i - 50]
        fun dn(i: Int) = i >= 50 && !e[i].isNaN() && !e[i - 50].isNaN() && e[i] < e[i - 50]
        FilterArrays(
            BooleanArray(sc.n) { up(it) && sc.close[it] > e[it] },
            BooleanArray(sc.n) { dn(it) && sc.close[it] < e[it] })
    }

    val vol = FilterDef("vol") { sc ->
        val vs = sc.smaOf(sc.volume, 20, "vol")
        both(sc.n) { !vs[it].isNaN() && sc.volume[it] > 1.2 * vs[it] }
    }

    /** Aggressive-buyer share of volume (taker buy / volume), smoothed over 3 bars. Needs taker data. */
    val flow = FilterDef("flow") { sc ->
        if (sc.takerBuy.none { it > 0 }) null else {
            val ratio = DoubleArray(sc.n) { if (sc.volume[it] > 0) sc.takerBuy[it] / sc.volume[it] else Double.NaN }
            val rs = sc.smaOf(ratio, 3, "takerratio")
            FilterArrays(
                BooleanArray(sc.n) { !rs[it].isNaN() && rs[it] > 0.5 },
                BooleanArray(sc.n) { !rs[it].isNaN() && rs[it] < 0.5 })
        }
    }

    val volatility = FilterDef("volatility") { sc ->
        val atr = sc.atr(14)
        val pct = DoubleArray(sc.n) { if (atr[it].isNaN()) Double.NaN else atr[it] / sc.close[it] }
        val avg = sc.smaOf(pct, 100, "atrpct")
        both(sc.n) { !pct[it].isNaN() && !avg[it].isNaN() && pct[it] > avg[it] }
    }

    val rsiMom = FilterDef("rsi") { sc ->
        val r = Indicators.rsi(sc.close, 14)
        FilterArrays(
            BooleanArray(sc.n) { !r[it].isNaN() && r[it] > 50 },
            BooleanArray(sc.n) { !r[it].isNaN() && r[it] < 50 })
    }

    val all = listOf(trend, regime, vol, flow, volatility, rsiMom) + Filters2.all

    /** Named combinations; each is the AND of its parts. */
    val sets: List<Pair<String, List<String>>> = listOf(
        "none" to emptyList(),
        "trend" to listOf("trend"),
        "trend+vol" to listOf("trend", "vol"),
        "trend+flow" to listOf("trend", "flow"),
        "trend+vol+flow" to listOf("trend", "vol", "flow"),
        "regime" to listOf("regime"),
        "regime+vol" to listOf("regime", "vol"),
        "vol" to listOf("vol"),
        "flow" to listOf("flow"),
        "volatility" to listOf("volatility"),
        "trend+rsi" to listOf("trend", "rsi")
    ) + Filters2.sets
}

object Catalogue {
    /** Builds every trigger x filter-set combination once and hands each to [action] (not retained). */
    fun forEachSet(sc: SeriesCache, action: (SetupSet) -> Unit) {
        val n = sc.n
        val trigs = Triggers.all().map { it.name to it.build(sc) }
        val filt = HashMap<String, FilterArrays?>()
        for (f in Filters.all) filt[f.name] = f.build(sc)
        for ((tn, t) in trigs) {
            for ((fname, parts) in Filters.sets) {
                val arrays = parts.map { filt[it] }
                if (arrays.any { it == null }) continue
                val setups = arrayOfNulls<Setup>(n)
                var any = false
                for (i in 0 until n) {
                    val d = t.dir[i]
                    if (d == 0 || t.stop[i].isNaN()) continue
                    if (d == 1 && arrays.all { it!!.longOk[i] }) { setups[i] = Setup(Side.LONG, t.stop[i]); any = true }
                    else if (d == -1 && arrays.all { it!!.shortOk[i] }) { setups[i] = Setup(Side.SHORT, t.stop[i]); any = true }
                }
                if (any) action(SetupSet(tn, fname, setups))
            }
        }
    }
}
