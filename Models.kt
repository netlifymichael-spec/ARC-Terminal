package com.arc.capital.engine

data class Candle(
    val time: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double
)

enum class Side { LONG, SHORT }

enum class ExitReason { STOP, TARGET, LIQUIDATION, TIMEOUT, END_OF_DATA }

data class Trade(
    val side: Side,
    val signalIdx: Int,
    val entryIdx: Int,
    val exitIdx: Int,
    val entryTime: Long,
    val exitTime: Long,
    val entry: Double,
    val exit: Double,
    val stop: Double,
    val target: Double,
    val notional: Double,
    val pnl: Double,
    val rMultiple: Double,
    val fees: Double,
    val reason: ExitReason
)

data class BacktestConfig(
    val initialEquity: Double = 1000.0,
    /** Fraction of equity risked per trade, e.g. 0.01 = 1%. */
    val riskPerTrade: Double = 0.01,
    val leverage: Double = 5.0,
    /** Taker fee per side, e.g. 0.0004 = 0.04%. */
    val feeRate: Double = 0.0004,
    /** Adverse slippage per market fill, as a fraction of price. */
    val slippage: Double = 0.0002,
    /** Maintenance margin rate used for the liquidation estimate. */
    val maintenanceMargin: Double = 0.005,
    val allowShort: Boolean = true
)

data class Metrics(
    val trades: Int,
    val winRate: Double,
    val profitFactor: Double,
    val totalReturn: Double,
    val cagr: Double,
    val maxDrawdown: Double,
    val sharpe: Double,
    val avgR: Double,
    val avgWinR: Double,
    val avgLossR: Double,
    /** Realised reward/risk = average win / average loss (in R). */
    val realizedRR: Double,
    val longestLosingStreak: Int,
    val liquidations: Int,
    val finalEquity: Double,
    /** False when the sample is too small to trust. */
    val reliable: Boolean
)

data class BacktestResult(
    val trades: List<Trade>,
    val equity: DoubleArray,
    val metrics: Metrics
)

data class BacktestReport(
    val full: BacktestResult,
    val inSample: BacktestResult,
    val outOfSample: BacktestResult,
    val splitIndex: Int
)

enum class Confidence { HIGH, MEDIUM, LOW, UNPROVEN }

data class Signal(
    val symbol: String,
    val strategy: String,
    val side: Side,
    val signalTime: Long,
    val entry: Double,
    val stop: Double,
    val target: Double,
    val riskReward: Double,
    val atr: Double,
    val stopDistancePct: Double,
    val historicalWinRate: Double,
    val historicalProfitFactor: Double,
    val sampleTrades: Int,
    val outOfSampleProfitFactor: Double,
    val confidence: Confidence
)
