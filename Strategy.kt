package com.arc.capital.engine

sealed interface Operand
data class Const(val value: Double) : Operand
/**
 * Indicator reference. ids: close, open, high, low, volume, sma, ema, rsi, macd, macd_signal,
 * macd_hist, bb_upper, bb_mid, bb_lower, atr, donch_high, donch_low, stoch_k, vol_sma.
 */
data class Ind(val id: String, val params: List<Double> = emptyList()) : Operand {
    fun key() = "$id:${params.joinToString(",")}"
}

enum class Op { CROSS_ABOVE, CROSS_BELOW, GREATER, LESS }

data class Cond(val left: Operand, val op: Op, val right: Operand)

/**
 * A rule-based strategy: all long rules must be true (AND) to go long, same for short.
 * Stop = ATR based (or fixed percent when stopPct > 0). Target = targetR times the stop distance.
 */
data class Strategy(
    val name: String,
    val longRules: List<Cond>,
    val shortRules: List<Cond>,
    val atrPeriod: Int = 14,
    val stopAtrMult: Double = 2.0,
    val stopPct: Double = 0.0,
    val targetR: Double = 2.0,
    val maxHoldBars: Int = 0
)

class SeriesCache(val candles: List<Candle>) {
    val n = candles.size
    val open = DoubleArray(n) { candles[it].open }
    val high = DoubleArray(n) { candles[it].high }
    val low = DoubleArray(n) { candles[it].low }
    val close = DoubleArray(n) { candles[it].close }
    val volume = DoubleArray(n) { candles[it].volume }
    val trades = DoubleArray(n) { candles[it].trades.toDouble() }
    val takerBuy = DoubleArray(n) { candles[it].takerBuyVol }
    private val cache = HashMap<String, DoubleArray>()
    val extra = HashMap<String, Any>()

    fun get(op: Operand): DoubleArray = when (op) {
        is Const -> cache.getOrPut("const:${op.value}") { DoubleArray(n) { op.value } }
        is Ind -> cache.getOrPut(op.key()) { build(op) }
    }

    fun ema(period: Int): DoubleArray = cache.getOrPut("ema:$period.0") { Indicators.ema(close, period) }

    fun smaOf(src: DoubleArray, period: Int, key: String): DoubleArray =
        cache.getOrPut("smaof:$key:$period") { Indicators.sma(src, period) }

    fun atr(period: Int): DoubleArray =
        cache.getOrPut("atr:$period.0") { Indicators.atr(high, low, close, period) }

    private fun build(op: Ind): DoubleArray {
        val p = op.params
        fun pi(i: Int, d: Int) = p.getOrNull(i)?.toInt() ?: d
        fun pd(i: Int, d: Double) = p.getOrNull(i) ?: d
        return when (op.id) {
            "close" -> close
            "open" -> open
            "high" -> high
            "low" -> low
            "volume" -> volume
            "sma" -> Indicators.sma(close, pi(0, 20))
            "ema" -> Indicators.ema(close, pi(0, 20))
            "rsi" -> Indicators.rsi(close, pi(0, 14))
            "macd" -> Indicators.macd(close, pi(0, 12), pi(1, 26), pi(2, 9)).macd
            "macd_signal" -> Indicators.macd(close, pi(0, 12), pi(1, 26), pi(2, 9)).signal
            "macd_hist" -> Indicators.macd(close, pi(0, 12), pi(1, 26), pi(2, 9)).hist
            "bb_upper" -> Indicators.bollinger(close, pi(0, 20), pd(1, 2.0)).upper
            "bb_mid" -> Indicators.bollinger(close, pi(0, 20), pd(1, 2.0)).mid
            "bb_lower" -> Indicators.bollinger(close, pi(0, 20), pd(1, 2.0)).lower
            "atr" -> Indicators.atr(high, low, close, pi(0, 14))
            "donch_high" -> Indicators.donchianHigh(high, pi(0, 20))
            "donch_low" -> Indicators.donchianLow(low, pi(0, 20))
            "stoch_k" -> Indicators.stochK(high, low, close, pi(0, 14))
            "vol_sma" -> Indicators.sma(volume, pi(0, 20))
            else -> throw IllegalArgumentException("Unknown indicator: ${op.id}")
        }
    }

    fun holds(c: Cond, i: Int): Boolean {
        if (i < 1) return false
        val l = get(c.left)
        val r = get(c.right)
        val l0 = l[i]; val r0 = r[i]
        if (l0.isNaN() || r0.isNaN()) return false
        return when (c.op) {
            Op.GREATER -> l0 > r0
            Op.LESS -> l0 < r0
            Op.CROSS_ABOVE -> {
                val l1 = l[i - 1]; val r1 = r[i - 1]
                !l1.isNaN() && !r1.isNaN() && l1 <= r1 && l0 > r0
            }
            Op.CROSS_BELOW -> {
                val l1 = l[i - 1]; val r1 = r[i - 1]
                !l1.isNaN() && !r1.isNaN() && l1 >= r1 && l0 < r0
            }
        }
    }

    /** +1 long, -1 short, 0 none, evaluated on the close of each bar. */
    fun signals(s: Strategy): IntArray {
        val out = IntArray(n)
        for (i in 1 until n) {
            val long = s.longRules.isNotEmpty() && s.longRules.all { holds(it, i) }
            val short = s.shortRules.isNotEmpty() && s.shortRules.all { holds(it, i) }
            out[i] = if (long && !short) 1 else if (short && !long) -1 else 0
        }
        return out
    }
}

object Presets {
    private fun c(id: String, vararg p: Double) = Ind(id, p.toList())
    private val close = Ind("close")

    val emaTrend = Strategy(
        name = "EMA 20/50 Trend",
        longRules = listOf(Cond(c("ema", 20.0), Op.CROSS_ABOVE, c("ema", 50.0)), Cond(c("rsi", 14.0), Op.GREATER, Const(50.0))),
        shortRules = listOf(Cond(c("ema", 20.0), Op.CROSS_BELOW, c("ema", 50.0)), Cond(c("rsi", 14.0), Op.LESS, Const(50.0))),
        stopAtrMult = 2.0, targetR = 2.0
    )
    val rsiReversion = Strategy(
        name = "RSI Reversion + EMA200",
        longRules = listOf(Cond(c("rsi", 14.0), Op.CROSS_ABOVE, Const(30.0)), Cond(close, Op.GREATER, c("ema", 200.0))),
        shortRules = listOf(Cond(c("rsi", 14.0), Op.CROSS_BELOW, Const(70.0)), Cond(close, Op.LESS, c("ema", 200.0))),
        stopAtrMult = 1.5, targetR = 1.5
    )
    val macdMomentum = Strategy(
        name = "MACD Momentum + EMA200",
        longRules = listOf(Cond(c("macd", 12.0, 26.0, 9.0), Op.CROSS_ABOVE, c("macd_signal", 12.0, 26.0, 9.0)), Cond(close, Op.GREATER, c("ema", 200.0))),
        shortRules = listOf(Cond(c("macd", 12.0, 26.0, 9.0), Op.CROSS_BELOW, c("macd_signal", 12.0, 26.0, 9.0)), Cond(close, Op.LESS, c("ema", 200.0))),
        stopAtrMult = 2.0, targetR = 2.5
    )
    val bollingerReversion = Strategy(
        name = "Bollinger Reversion",
        longRules = listOf(Cond(close, Op.CROSS_ABOVE, c("bb_lower", 20.0, 2.0)), Cond(c("rsi", 14.0), Op.LESS, Const(45.0))),
        shortRules = listOf(Cond(close, Op.CROSS_BELOW, c("bb_upper", 20.0, 2.0)), Cond(c("rsi", 14.0), Op.GREATER, Const(55.0))),
        stopAtrMult = 1.5, targetR = 1.5
    )
    val donchianBreakout = Strategy(
        name = "Donchian 20 Breakout",
        longRules = listOf(Cond(close, Op.CROSS_ABOVE, c("donch_high", 20.0))),
        shortRules = listOf(Cond(close, Op.CROSS_BELOW, c("donch_low", 20.0))),
        stopAtrMult = 2.0, targetR = 3.0
    )

    val all = listOf(emaTrend, rsiReversion, macdMomentum, bollingerReversion, donchianBreakout)
}
