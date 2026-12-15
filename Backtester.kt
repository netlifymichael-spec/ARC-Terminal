package com.arc.capital.engine

import java.time.Instant
import java.time.ZoneOffset
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Bar-by-bar backtester for perpetual-style long/short trading.
 * - A setup is read on the close of bar i; the order fills at the OPEN of bar i+1 (no lookahead).
 * - Risk rule: the loss if the stop is hit (stop distance + fees + slippage) is sized to riskPerTrade of equity.
 *   Size is reduced, never the stop moved, when leverage caps bind.
 * - Leverage per trade = min(maxLeverage, level that keeps liquidation >= liqBuffer x stop distance away).
 * - Stop/target are checked intrabar; if both fall inside one bar the STOP is assumed first (conservative).
 * - Gaps through a level fill at the open, not at the level.
 */
object Backtester {

    fun barsPerYear(candles: List<Candle>): Double {
        if (candles.size < 2) return 365.0
        val step = (candles[1].time - candles[0].time).coerceAtLeast(1L)
        return 365.25 * 24 * 3600 * 1000 / step
    }

    fun runSetups(
        candles: List<Candle>, setups: Array<Setup?>, targetR: Double,
        cfg: BacktestConfig = BacktestConfig(), maxHoldBars: Int = 0,
        funding: FundingSeries? = null
    ): BacktestResult {
        val n = candles.size
        val eq = DoubleArray(n) { cfg.initialEquity }
        val trades = ArrayList<Trade>()
        var equity = cfg.initialEquity
        var i = 0
        while (i < n - 1) {
            eq[i] = equity
            val s = setups[i]
            if (s == null || equity <= 0.0 || (s.side == Side.SHORT && !cfg.allowShort)) { i++; continue }

            val side = s.side
            val sign = if (side == Side.LONG) 1.0 else -1.0
            val entry = candles[i + 1].open * (1 + sign * cfg.slippage)
            val stop = s.stop
            val validSide = if (side == Side.LONG) stop < entry else stop > entry
            val stopDist = abs(entry - stop)
            val stopPct = stopDist / entry
            if (stop.isNaN() || !validSide || stopPct < 0.0005 || stopPct > 0.15) { i++; continue }

            val liqDist = cfg.liqBuffer * stopPct + cfg.maintenanceMargin
            val lev = min(cfg.maxLeverage, 1.0 / liqDist)
            if (lev < 1.0) { i++; continue }
            val costPct = 2 * cfg.feeRate + 2 * cfg.slippage
            val riskAmount = equity * cfg.riskPerTrade
            val notional = min(riskAmount / (stopPct + costPct), equity * lev)
            val target = entry + sign * stopDist * targetR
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
                    exitPrice = raw * (1 - sign * cfg.slippage)
                    reason = ExitReason.STOP
                    break
                }
                if (targetHit) {
                    val gap = if (side == Side.LONG) b.open >= target else b.open <= target
                    exitPrice = if (gap) b.open else target
                    reason = ExitReason.TARGET
                    break
                }
                if (maxHoldBars > 0 && j - (i + 1) >= maxHoldBars) {
                    exitPrice = b.close * (1 - sign * cfg.slippage)
                    reason = ExitReason.TIMEOUT
                    break
                }
                eq[j] = equity + notional * sign * (b.close / entry - 1) - entryFee
                j++
            }
            if (j >= n) { j = n - 1; exitPrice = candles[j].close; reason = ExitReason.END_OF_DATA }

            val pnlGross = notional * sign * (exitPrice / entry - 1)
            val fees = entryFee + notional * (exitPrice / entry) * cfg.feeRate
            val fundSum = (funding ?: FundingSeries(LongArray(0), DoubleArray(0)))
                .sum(candles[i + 1].time, candles[j].time, cfg.fundingBaseline)
            val fundingCost = notional * sign * fundSum
            val net = pnlGross - fees - fundingCost
            equity = max(0.0, equity + net)
            eq[j] = equity
            trades.add(
                Trade(side, i, i + 1, j, candles[i + 1].time, candles[j].time, entry, exitPrice,
                    stop, target, notional, net, net / riskAmount, fees, reason, fundingCost)
            )
            i = j
        }
        for (k in i until n) eq[k] = equity
        return BacktestResult(trades, eq, computeMetrics(trades, eq, cfg, barsPerYear(candles)))
    }

    fun runRange(
        candles: List<Candle>, setups: Array<Setup?>, targetR: Double, cfg: BacktestConfig, from: Int, to: Int,
        funding: FundingSeries? = null
    ): BacktestResult {
        val a = from.coerceIn(0, candles.size)
        val b = to.coerceIn(a, candles.size)
        return runSetups(candles.subList(a, b), setups.copyOfRange(a, b), targetR, cfg, 0, funding)
    }

    /** Sum of R multiples per calendar year (UTC) of the trades' entries. */
    fun yearlyR(trades: List<Trade>): Map<Int, Double> {
        val out = java.util.TreeMap<Int, Double>()
        for (t in trades) {
            val y = Instant.ofEpochMilli(t.entryTime).atZone(ZoneOffset.UTC).year
            out[y] = (out[y] ?: 0.0) + t.rMultiple
        }
        return out
    }

    // ---- rule-based Strategy adapter (ATR stops) -------------------------------------------------

    fun run(candles: List<Candle>, strategy: Strategy, cfg: BacktestConfig = BacktestConfig()): BacktestResult {
        val n = candles.size
        if (n < 3) return runSetups(candles, arrayOfNulls(n), strategy.targetR, cfg)
        val sc = SeriesCache(candles)
        val sig = sc.signals(strategy)
        val atr = sc.atr(strategy.atrPeriod)
        val setups = arrayOfNulls<Setup>(n)
        for (i in 1 until n) {
            val d = sig[i]
            if (d == 0 || atr[i].isNaN()) continue
            val dist = if (strategy.stopPct > 0) sc.close[i] * strategy.stopPct else atr[i] * strategy.stopAtrMult
            setups[i] = if (d == 1) Setup(Side.LONG, sc.close[i] - dist) else Setup(Side.SHORT, sc.close[i] + dist)
        }
        return runSetups(candles, setups, strategy.targetR, cfg, strategy.maxHoldBars)
    }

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
