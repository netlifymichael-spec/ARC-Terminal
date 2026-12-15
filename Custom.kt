package com.arc.capital.engine

import kotlin.math.max
import kotlin.math.min

/**
 * Plain-text strategies written by the user. Example (blank line between strategies):
 *
 *   strategy: My RSI pullback
 *   long: rsi(14) crosses_above 30 and close > ema(200)
 *   short: rsi(14) crosses_below 70 and close < ema(200)
 *   stop: wick            (or: atr 2    or: percent 1.5)
 *   target: 2R
 *
 * Indicators: close open high low volume sma(n) ema(n) rsi(n) macd macd_signal macd_hist bb_upper(n,k) bb_mid(n,k)
 *             bb_lower(n,k) atr(n) donch_high(n) donch_low(n) stoch_k(n) vol_sma(n)
 * Operators: crosses_above crosses_below > <      Join conditions with: and
 */
class CustomStrategy(
    val name: String, val strategy: Strategy, val structStop: Boolean, val atrMult: Double, val pctStop: Double, val targetR: Double
)

object CustomStrategies {
    private val known = setOf("close", "open", "high", "low", "volume", "sma", "ema", "rsi", "macd", "macd_signal", "macd_hist",
        "bb_upper", "bb_mid", "bb_lower", "atr", "donch_high", "donch_low", "stoch_k", "vol_sma")

    private fun operand(tok: String): Operand {
        val t = tok.trim().lowercase()
        t.toDoubleOrNull()?.let { return Const(it) }
        val m = Regex("^([a-z_]+)(?:\\(([^)]*)\\))?$").matchEntire(t) ?: throw IllegalArgumentException("cannot read '$tok'")
        val id = m.groupValues[1]
        require(id in known) { "unknown indicator '$id'" }
        val params = m.groupValues[2].split(",").map { it.trim() }.filter { it.isNotEmpty() }.map { it.toDouble() }
        return Ind(id, params)
    }

    private fun conditions(text: String): List<Cond> =
        text.split(Regex("\\band\\b", RegexOption.IGNORE_CASE)).map { part ->
            val p = part.trim()
            val m = Regex("^(.+?)\\s+(crosses_above|crosses_below|>|<)\\s+(.+)$", RegexOption.IGNORE_CASE).matchEntire(p)
                ?: throw IllegalArgumentException("cannot read condition '$p'")
            val op = when (m.groupValues[2].lowercase()) {
                "crosses_above" -> Op.CROSS_ABOVE; "crosses_below" -> Op.CROSS_BELOW; ">" -> Op.GREATER; else -> Op.LESS
            }
            Cond(operand(m.groupValues[1]), op, operand(m.groupValues[3]))
        }

    fun parse(text: String): List<CustomStrategy> {
        val out = ArrayList<CustomStrategy>()
        val blocks = text.replace("\r", "").split(Regex("\\n\\s*\\n"))
        for (block in blocks) {
            var name: String? = null; var long = ""; var short = ""; var stop = "atr 2"; var target = "2R"
            for (raw in block.lines()) {
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val idx = line.indexOf(':'); if (idx < 0) continue
                val key = line.substring(0, idx).trim().lowercase(); val v = line.substring(idx + 1).trim()
                when (key) { "strategy" -> name = v; "long" -> long = v; "short" -> short = v; "stop" -> stop = v; "target" -> target = v }
            }
            if (name == null) continue
            val longRules = if (long.isBlank()) emptyList() else conditions(long)
            val shortRules = if (short.isBlank()) emptyList() else conditions(short)
            val s = stop.lowercase().split(Regex("\\s+"))
            val struct = s[0] == "wick"
            val atrMult = if (s[0] == "atr") s.getOrNull(1)?.toDoubleOrNull() ?: 2.0 else 2.0
            val pct = if (s[0] == "percent") (s.getOrNull(1)?.toDoubleOrNull() ?: 1.0) / 100.0 else 0.0
            val tr = target.lowercase().removeSuffix("r").trim().toDouble()
            out += CustomStrategy(name, Strategy(name, longRules, shortRules), struct, atrMult, pct, tr)
        }
        return out
    }

    fun setups(sc: SeriesCache, cs: CustomStrategy): Array<Setup?> {
        val dirs = sc.signals(cs.strategy)
        val atr = sc.atr(14)
        val out = arrayOfNulls<Setup>(sc.n)
        for (i in 1 until sc.n) {
            val d = dirs[i]; val a = atr[i]
            if (d == 0 || a.isNaN()) continue
            val stop: Double = when {
                cs.pctStop > 0 -> if (d == 1) sc.close[i] * (1 - cs.pctStop) else sc.close[i] * (1 + cs.pctStop)
                cs.structStop -> if (d == 1) { var m = Double.POSITIVE_INFINITY; for (j in max(0, i - 4)..i) m = min(m, sc.low[j]); m - 0.1 * a }
                                 else { var m = Double.NEGATIVE_INFINITY; for (j in max(0, i - 4)..i) m = max(m, sc.high[j]); m + 0.1 * a }
                else -> if (d == 1) sc.close[i] - cs.atrMult * a else sc.close[i] + cs.atrMult * a
            }
            out[i] = Setup(if (d == 1) Side.LONG else Side.SHORT, stop)
        }
        return out
    }
}
