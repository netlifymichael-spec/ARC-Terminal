package com.arc.capital.engine

import kotlin.math.max

object SignalEngine {

    /**
     * Evaluate the LAST CLOSED candle. Pass only closed candles (drop the still-forming one).
     * The signal carries the strategy's historical stats so "probability" is evidence, not a promise.
     */
    fun evaluate(
        symbol: String,
        candles: List<Candle>,
        strategy: Strategy,
        report: BacktestReport,
        cfg: BacktestConfig = BacktestConfig()
    ): Signal? {
        val n = candles.size
        if (n < 3) return null
        val sc = SeriesCache(candles)
        val i = n - 1
        val dir = sc.signals(strategy)[i]
        if (dir == 0 || (dir == -1 && !cfg.allowShort)) return null
        val a = sc.atr(strategy.atrPeriod)[i]
        if (a.isNaN()) return null

        val side = if (dir == 1) Side.LONG else Side.SHORT
        val sign = if (dir == 1) 1.0 else -1.0
        val entry = candles[i].close
        val dist = if (strategy.stopPct > 0) entry * strategy.stopPct else a * strategy.stopAtrMult
        if (dist <= 0.0 || dist >= entry) return null
        val stop = entry - sign * dist
        val target = entry + sign * dist * strategy.targetR
        val m = report.full.metrics
        val o = report.outOfSample.metrics

        return Signal(
            symbol = symbol, strategy = strategy.name, side = side, signalTime = candles[i].time,
            entry = entry, stop = stop, target = target, riskReward = strategy.targetR, atr = a,
            stopDistancePct = dist / entry,
            historicalWinRate = m.winRate, historicalProfitFactor = m.profitFactor, sampleTrades = m.trades,
            outOfSampleProfitFactor = o.profitFactor,
            confidence = confidence(report)
        )
    }

    fun confidence(r: BacktestReport): Confidence {
        val f = r.full.metrics
        val o = r.outOfSample.metrics
        val ins = r.inSample.metrics
        if (!f.reliable || f.totalReturn <= 0) return if (f.trades < 30) Confidence.UNPROVEN else Confidence.LOW
        val oosGood = o.trades >= 10 && o.profitFactor > 1.2 && o.totalReturn > 0
        val consistent = ins.profitFactor > 1.2 && oosGood
        return when {
            consistent && f.maxDrawdown < 0.35 && f.liquidations == 0 -> Confidence.HIGH
            oosGood || (f.profitFactor > 1.3 && f.maxDrawdown < 0.5) -> Confidence.MEDIUM
            else -> Confidence.LOW
        }
    }

    /** Run every strategy on one symbol and return the best signals (those firing now), best first. */
    fun scan(
        symbol: String, candles: List<Candle>, strategies: List<Strategy>, cfg: BacktestConfig = BacktestConfig()
    ): List<Signal> =
        strategies.mapNotNull { s ->
            val rep = Backtester.report(candles, s, cfg)
            evaluate(symbol, candles, s, rep, cfg)
        }.sortedWith(compareByDescending<Signal> { it.confidence.ordinal * -1 }.thenByDescending { max(0.0, it.outOfSampleProfitFactor) })
}
