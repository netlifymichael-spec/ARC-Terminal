package com.arc.capital.engine

import kotlin.math.min

/** Funding settlements (time in ms, rate per settlement). Positive rate: longs pay shorts. */
class FundingSeries(val times: LongArray, val rates: DoubleArray) {
    private fun boundaries(a: Long, b: Long): Int {
        val h8 = 8 * 3600_000L
        return (Math.floorDiv(b, h8) - Math.floorDiv(a, h8)).toInt()
    }

    /** Sum of funding rates over settlements in (fromExcl, toIncl]. Before the first record the baseline per 8h is used. */
    fun sum(fromExcl: Long, toIncl: Long, baseline: Double): Double {
        if (toIncl <= fromExcl) return 0.0
        var total = 0.0
        val firstT = if (times.isEmpty()) Long.MAX_VALUE else times[0]
        val baseTo = min(toIncl, if (firstT == Long.MAX_VALUE) toIncl else firstT - 1)
        if (baseTo > fromExcl) total += baseline * boundaries(fromExcl, baseTo)
        var lo = 0; var hi = times.size
        while (lo < hi) { val mid = (lo + hi) ushr 1; if (times[mid] <= fromExcl) lo = mid + 1 else hi = mid }
        var k = lo
        while (k < times.size && times[k] <= toIncl) { total += rates[k]; k++ }
        return total
    }
}
