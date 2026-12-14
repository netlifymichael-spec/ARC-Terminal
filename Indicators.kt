package com.arc.capital.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Pure functions. Every value at index i uses data up to and including i only (no lookahead). */
object Indicators {

    private fun nans(n: Int) = DoubleArray(n) { Double.NaN }

    fun sma(src: DoubleArray, n: Int): DoubleArray {
        val out = nans(src.size)
        if (n <= 0) return out
        var sum = 0.0
        var cnt = 0
        for (i in src.indices) {
            val v = src[i]
            if (v.isNaN()) { sum = 0.0; cnt = 0; continue }
            sum += v
            cnt++
            if (cnt > n) { sum -= src[i - n]; cnt = n }
            if (cnt == n) out[i] = sum / n
        }
        return out
    }

    fun ema(src: DoubleArray, n: Int): DoubleArray {
        val out = nans(src.size)
        if (n <= 0) return out
        val k = 2.0 / (n + 1)
        var run = 0
        var sum = 0.0
        var prev = Double.NaN
        for (i in src.indices) {
            val v = src[i]
            if (v.isNaN()) { run = 0; sum = 0.0; prev = Double.NaN; continue }
            if (prev.isNaN()) {
                run++
                sum += v
                if (run == n) { prev = sum / n; out[i] = prev }
            } else {
                prev = v * k + prev * (1 - k)
                out[i] = prev
            }
        }
        return out
    }

    private fun rsiValue(avgGain: Double, avgLoss: Double): Double = when {
        avgLoss == 0.0 && avgGain == 0.0 -> 50.0
        avgLoss == 0.0 -> 100.0
        else -> 100.0 - 100.0 / (1.0 + avgGain / avgLoss)
    }

    /** Wilder's RSI. */
    fun rsi(close: DoubleArray, n: Int): DoubleArray {
        val out = nans(close.size)
        if (n <= 0 || close.size <= n) return out
        var gain = 0.0
        var loss = 0.0
        for (i in 1..n) {
            val d = close[i] - close[i - 1]
            if (d > 0) gain += d else loss -= d
        }
        var ag = gain / n
        var al = loss / n
        out[n] = rsiValue(ag, al)
        for (i in n + 1 until close.size) {
            val d = close[i] - close[i - 1]
            val g = if (d > 0) d else 0.0
            val l = if (d < 0) -d else 0.0
            ag = (ag * (n - 1) + g) / n
            al = (al * (n - 1) + l) / n
            out[i] = rsiValue(ag, al)
        }
        return out
    }

    data class Macd(val macd: DoubleArray, val signal: DoubleArray, val hist: DoubleArray)

    fun macd(close: DoubleArray, fast: Int = 12, slow: Int = 26, signal: Int = 9): Macd {
        val f = ema(close, fast)
        val s = ema(close, slow)
        val m = DoubleArray(close.size) { if (f[it].isNaN() || s[it].isNaN()) Double.NaN else f[it] - s[it] }
        val sig = ema(m, signal)
        val h = DoubleArray(close.size) { if (m[it].isNaN() || sig[it].isNaN()) Double.NaN else m[it] - sig[it] }
        return Macd(m, sig, h)
    }

    data class Bands(val mid: DoubleArray, val upper: DoubleArray, val lower: DoubleArray)

    fun bollinger(close: DoubleArray, n: Int = 20, k: Double = 2.0): Bands {
        val mid = sma(close, n)
        val up = nans(close.size)
        val lo = nans(close.size)
        for (i in close.indices) {
            val m = mid[i]
            if (m.isNaN()) continue
            var acc = 0.0
            for (j in i - n + 1..i) { val d = close[j] - m; acc += d * d }
            val sd = sqrt(acc / n)
            up[i] = m + k * sd
            lo[i] = m - k * sd
        }
        return Bands(mid, up, lo)
    }

    /** Wilder's ATR. */
    fun atr(high: DoubleArray, low: DoubleArray, close: DoubleArray, n: Int = 14): DoubleArray {
        val size = close.size
        val out = nans(size)
        if (n <= 0 || size <= n) return out
        val tr = DoubleArray(size)
        tr[0] = high[0] - low[0]
        for (i in 1 until size) {
            tr[i] = max(high[i] - low[i], max(abs(high[i] - close[i - 1]), abs(low[i] - close[i - 1])))
        }
        var a = 0.0
        for (i in 1..n) a += tr[i]
        a /= n
        out[n] = a
        for (i in n + 1 until size) {
            a = (a * (n - 1) + tr[i]) / n
            out[i] = a
        }
        return out
    }

    /** Highest high of the previous n bars (current bar excluded, so a close above it is a breakout). */
    fun donchianHigh(high: DoubleArray, n: Int): DoubleArray {
        val out = nans(high.size)
        for (i in n until high.size) {
            var m = Double.NEGATIVE_INFINITY
            for (j in i - n until i) m = max(m, high[j])
            out[i] = m
        }
        return out
    }

    fun donchianLow(low: DoubleArray, n: Int): DoubleArray {
        val out = nans(low.size)
        for (i in n until low.size) {
            var m = Double.POSITIVE_INFINITY
            for (j in i - n until i) m = min(m, low[j])
            out[i] = m
        }
        return out
    }

    fun stochK(high: DoubleArray, low: DoubleArray, close: DoubleArray, n: Int = 14): DoubleArray {
        val out = nans(close.size)
        for (i in n - 1 until close.size) {
            var hh = Double.NEGATIVE_INFINITY
            var ll = Double.POSITIVE_INFINITY
            for (j in i - n + 1..i) { hh = max(hh, high[j]); ll = min(ll, low[j]) }
            out[i] = if (hh == ll) 50.0 else (close[i] - ll) / (hh - ll) * 100.0
        }
        return out
    }
}
