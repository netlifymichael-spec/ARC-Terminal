package com.arc.capital.engine

import kotlin.math.max
import kotlin.math.min

/**
 * Stage 2: confluence of the trigger families that showed breadth in stage 1.
 * Two different triggers must agree on direction within a short window (and one must fire on the current bar);
 * stop = the wider of the stops of the triggers firing now. Filters and exit modes are then applied on top.
 */
object Stage2 {
    private val poolNames = listOf(
        "Volume surge [SL 2ATR]", "Volume surge [SL wick]",
        "Donchian 20 [SL wick]", "Donchian 55 [SL wick]",
        "Accumulation/distribution breakout [SL range]",
        "EMA 20/50 cross [SL 2ATR]", "BB squeeze breakout [SL 2ATR]", "MACD cross [SL 2ATR]"
    )
    private val filterSetNames = listOf("trend", "trend+vol", "trend+flow", "regime+vol")
    val windows = listOf(3, 6)

    private fun family(name: String) = when {
        name.startsWith("Volume surge") -> "vol"
        name.startsWith("Donchian") -> "donchian"
        name.startsWith("Accumulation") -> "accum"
        name.startsWith("EMA") -> "ema"
        name.startsWith("BB") -> "bb"
        else -> "macd"
    }

    /** dir at bar i: +1/-1 when both triggers fired that way within the window and one fires now. */
    fun confluence(n: Int, a: TriggerOut, b: TriggerOut, window: Int): TriggerOut {
        val out = TriggerOut(n)
        for (i in window until n) {
            for (d in intArrayOf(1, -1)) {
                var aAny = false; var bAny = false
                for (j in i - window + 1..i) { if (a.dir[j] == d) aAny = true; if (b.dir[j] == d) bAny = true }
                val aNow = a.dir[i] == d; val bNow = b.dir[i] == d
                if (aAny && bAny && (aNow || bNow)) {
                    var stop = Double.NaN
                    if (aNow && !a.stop[i].isNaN()) stop = a.stop[i]
                    if (bNow && !b.stop[i].isNaN()) stop = if (stop.isNaN()) b.stop[i] else if (d == 1) min(stop, b.stop[i]) else max(stop, b.stop[i])
                    if (!stop.isNaN() && out.dir[i] == 0) { out.dir[i] = d; out.stop[i] = stop }
                }
            }
        }
        return out
    }

    private fun setupsFor(t: TriggerOut, arrays: List<FilterArrays>): Array<Setup?>? {
        val n = t.dir.size
        val setups = arrayOfNulls<Setup>(n)
        var any = false
        for (i in 0 until n) {
            val d = t.dir[i]
            if (d == 0 || t.stop[i].isNaN()) continue
            if (d == 1 && arrays.all { it.longOk[i] }) { setups[i] = Setup(Side.LONG, t.stop[i]); any = true }
            else if (d == -1 && arrays.all { it.shortOk[i] }) { setups[i] = Setup(Side.SHORT, t.stop[i]); any = true }
        }
        return if (any) setups else null
    }

    fun forEachSet(sc: SeriesCache, action: (SetupSet) -> Unit) {
        val defs = Triggers.all().filter { it.name in poolNames }
        val trigs = defs.map { it.name to it.build(sc) }
        val filt = HashMap<String, FilterArrays?>()
        for (f in Filters.all) filt[f.name] = f.build(sc)
        val sets = Filters.sets.filter { it.first in filterSetNames }
        fun arraysOf(parts: List<String>): List<FilterArrays>? {
            val l = parts.map { filt[it] }
            return if (l.any { it == null }) null else l.map { it!! }
        }
        for ((tn, t) in trigs) for ((fname, parts) in sets) {
            val arr = arraysOf(parts) ?: continue
            setupsFor(t, arr)?.let { action(SetupSet(tn, fname, it)) }
        }
        for (x in trigs.indices) for (y in x + 1 until trigs.size) {
            if (family(trigs[x].first) == family(trigs[y].first)) continue
            for (w in windows) {
                val ens = confluence(sc.n, trigs[x].second, trigs[y].second, w)
                val name = "${trigs[x].first} + ${trigs[y].first} (within $w bars)"
                for ((fname, parts) in sets) {
                    val arr = arraysOf(parts) ?: continue
                    setupsFor(ens, arr)?.let { action(SetupSet(name, fname, it)) }
                }
            }
        }
    }
}
