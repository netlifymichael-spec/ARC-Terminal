package com.arc.capital.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Bar-by-bar backtester.
 * - Signal is read on the close of bar i; the order fills at the OPEN of bar i+1 (no lookahead).
 * - Stop/target are checked intrabar; if both fall inside one bar the STOP is assumed first (conservative).
 * - Gaps through a level fill at the open, not at the level.
 * - Fees and slippage on every fill, isolated-margin liquidation estimate for leveraged futures.
 */
object Backtester {

    fun barsPerYear(candles: List<Candle>): Double {
        if (candles.size < 2) return 365.0
        val step = (candles[1].time - candles[0].time).coerceAtLeast(1L)
        return 365.25 * 24 * 3600 * 1000 / step
    }

    fun run(candles: List<Candle>, strategy: Strategy, cfg: BacktestConfig = BacktestConfig()): BacktestResult {
        val n = candles.size
        val eq = DoubleArray(n) { cfg.initialEquity }
        val trades = ArrayList<Trade>()
        if (n < 3) return BacktestResult(trades, eq, computeMetrics(trades, eq, cfg, 365.0))

        val sc = SeriesCache(candles)
        val sig = sc.signals(strategy)
        val atr = sc.atr(strategy.atrPeriod)
        var equity = cfg.initialEquity
        var i = 1

        while (i < n - 1) {
            eq[i] = equity
            val dir = sig[i]
            if (dir == 0 || (dir == -1 && !cfg.allowShort) || equity <= 0.0) { i++; continue }

            val side = if (dir == 1) Side.LONG else Side.SHORT
            val sign = if (side == Side.LONG) 1.0 else -1.0
            val a = atr[i]
            val entryBar = candles[i + 1]
            val entry = entryBar.open * (1 + sign * cfg.slippage)
            val stopDist = if (strategy.stopPct > 0) entry * strategy.stopPct else a * strategy.stopAtrMult
            if (a.isNaN() || stopDist <= 0.0 || stopDist >= entry) { i++; continue }

            var stop = entry - sign * stopDist
            val target = entry + sign * stopDist * strategy.targetR
            val liq = entry * (1 - sign * (1.0 / cfg.leverage - cfg.maintenanceMargin))
            val stopBeyondLiq = if (side == Side.LONG) stop <= liq else stop >= liq
            if (stopBeyondLiq) stop = liq

            val riskAmount = equity * cfg.riskPerTrade
            var notional = riskAmount / (stopDist / entry)
            notional = min(notional, equity * cfg.leverage)
            val entryFee = notional * cfg.feeRate

            var exitPrice = Double.NaN
            var reason = ExitReason.END_OF_DATA
            var j = i + 1
            while (j < n) {
                val b = candles[j]
                val stopHit = if (side == Side.LONG) b.low <= stop else b.high >= stop
                val targetHit = if (side == Side.LONG) b.high >= target else b.low <= target
                if (stopHit) {
                    val gap = if (side == Side.LONG) b.open <= stop else b.open >= stop
                    val raw = if (gap) b.open else stop
                    reason = if (stopBeyondLiq) ExitReason.LIQUIDATION else ExitReason.STOP
                    exitPrice = if (reason == ExitReason.LIQUIDATION) raw else raw * (1 - sign * cfg.slippage)
                    break
                }
                if (targetHit) {
                    val gap = if (side == Side.LONG) b.open >= target else b.open <= target
                    exitPrice = if (gap) b.open else target
                    reason = ExitReason.TARGET
                    break
                }
                if (strategy.maxHoldBars > 0 && j - (i + 1) >= strategy.maxHoldBars) {
                    exitPrice = b.close * (1 - sign * cfg.slippage)
                    reason = ExitReason.TIMEOUT
                    break
                }
                // mark to market (unrealised, entry fee already paid)
                eq[j] = equity + notional * sign * (b.close / entry - 1) - entryFee
                j++
            }
            if (j >= n) { j = n - 1; exitPrice = candles[j].close; reason = ExitReason.END_OF_DATA }

            var pnl = notional * sign * (exitPrice / entry - 1)
            val exitFee = notional * (exitPrice / entry) * cfg.feeRate
            if (reason == ExitReason.LIQUIDATION) pnl = -(notional / cfg.leverage) + 0.0 // isolated margin lost
            val fees = entryFee + exitFee
            val net = if (reason == ExitReason.LIQUIDATION) pnl - entryFee else pnl - fees
            val r = if (riskAmount > 0) net / riskAmount else 0.0

            equity = max(0.0, equity + net)
            eq[j] = equity
            trades.add(
                Trade(
                    side, i, i + 1, j, candles[i + 1].time, candles[j].time, entry, exitPrice,
                    stop, target, notional, net, r, fees, reason
                )
            )
            i = j
        }
        // carry equity forward to the last bar
        for (k in i until n) eq[k] = if (k == i) eq[k] else equity
        eq[n - 1] = equity
        return BacktestResult(trades, eq, computeMetrics(trades, eq, cfg, barsPerYear(candles)))
    }

    /** In-sample / out-of-sample split guards against overfitting: judge a strategy on the part it never saw. */
    fun report(
        candles: List<Candle>, strategy: Strategy, cfg: BacktestConfig = BacktestConfig(),
        oosFraction: Double = 0.3, warmup: Int = 250
    ): BacktestReport {
        val full = run(candles, strategy, cfg)
        val split = ((candles.size * (1 - oosFraction)).toInt()).coerceIn(warmup, candles.size - 3)
        val ins = run(candles.subList(0, split), strategy, cfg)
        val oos = run(candles.subList(max(0, split - warmup), candles.size), strategy, cfg)
        return BacktestReport(full, ins, oos, split)
    }

    fun computeMetrics(trades: List<Trade>, eq: DoubleArray, cfg: BacktestConfig, barsPerYear: Double): Metrics {
        val n = trades.size
        val wins = trades.filter { it.pnl > 0 }
        val losses = trades.filter { it.pnl <= 0 }
        val grossWin = wins.sumOf { it.pnl }
        val grossLoss = abs(losses.sumOf { it.pnl })
        val pf = when {
            grossLoss == 0.0 && grossWin > 0 -> Double.POSITIVE_INFINITY
            grossLoss == 0.0 -> 0.0
            else -> grossWin / grossLoss
        }
        val finalEq = if (eq.isEmpty()) cfg.initialEquity else eq.last()
        val years = max(eq.size / barsPerYear, 1e-9)
        val cagr = if (finalEq > 0) (finalEq / cfg.initialEquity).pow(1.0 / years) - 1 else -1.0

        var peak = Double.NEGATIVE_INFINITY
        var maxDd = 0.0
        for (v in eq) { peak = max(peak, v); if (peak > 0) maxDd = max(maxDd, (peak - v) / peak) }

        var sum = 0.0; var sumSq = 0.0; var cnt = 0
        for (k in 1 until eq.size) {
            if (eq[k - 1] > 0) {
                val rr = eq[k] / eq[k - 1] - 1
                sum += rr; sumSq += rr * rr; cnt++
            }
        }
        val mean = if (cnt > 0) sum / cnt else 0.0
        val varr = if (cnt > 1) (sumSq - cnt * mean * mean) / (cnt - 1) else 0.0
        val sd = sqrt(max(varr, 0.0))
        val sharpe = if (sd > 0) mean / sd * sqrt(barsPerYear) else 0.0

        var streak = 0; var longest = 0
        for (t in trades) { if (t.pnl <= 0) { streak++; longest = max(longest, streak) } else streak = 0 }

        val avgWinR = if (wins.isNotEmpty()) wins.map { it.rMultiple }.average() else 0.0
        val avgLossR = if (losses.isNotEmpty()) losses.map { it.rMultiple }.average() else 0.0
        return Metrics(
            trades = n,
            winRate = if (n > 0) wins.size.toDouble() / n else 0.0,
            profitFactor = pf,
            totalReturn = finalEq / cfg.initialEquity - 1,
            cagr = cagr,
            maxDrawdown = maxDd,
            sharpe = sharpe,
            avgR = if (n > 0) trades.map { it.rMultiple }.average() else 0.0,
            avgWinR = avgWinR,
            avgLossR = avgLossR,
            realizedRR = if (avgLossR < 0) avgWinR / abs(avgLossR) else 0.0,
            longestLosingStreak = longest,
            liquidations = trades.count { it.reason == ExitReason.LIQUIDATION },
            finalEquity = finalEq,
            reliable = n >= 30
        )
    }
}
