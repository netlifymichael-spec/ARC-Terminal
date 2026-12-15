package com.arc.capital.engine

data class Candle(
    val time: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double,
    /** Number of trades in the candle (Binance archive column 'count'). 0 when unknown. */
    val trades: Int = 0,
    /** Taker buy base volume (aggressive buyers). 0 when unknown. */
    val takerBuyVol: Double = 0.0
)

/** An entry idea evaluated on the close of a bar. Stop is an absolute price (wick, zone edge, ATR...). */
data class Setup(val side: Side, val stop: Double)

enum class Side { LONG, SHORT }

/** FIXED: one stop, one target. PARTIAL_BE: close half at +1R, move the stop on the rest to break-even, rest runs to the target. */
enum class ExitMode { FIXED, PARTIAL_BE }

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
    val reason: ExitReason,
    /** Funding paid (positive) or received (negative), already included in pnl. */
    val funding: Double = 0.0
)

data class BacktestConfig(
    val initialEquity: Double = 1000.0,
    /** Fraction of equity risked per trade, e.g. 0.01 = 1%. */
    val riskPerTrade: Double = 0.01,
    /** Upper bound for leverage. Actual leverage is chosen per trade so the liquidation price stays well beyond the stop. */
    val maxLeverage: Double = 25.0,
    /** Liquidation distance must be at least this many times the stop distance. */
    val liqBuffer: Double = 2.0,
    /** Taker fee per side, e.g. 0.0004 = 0.04%. */
    val feeRate: Double = 0.0004,
    /** Adverse slippage per market fill, as a fraction of price. */
    val slippage: Double = 0.0002,
    /** Maintenance margin rate used for the liquidation estimate. */
    val maintenanceMargin: Double = 0.005,
    val allowShort: Boolean = true,
    /** Funding per 8h used where no real funding data exists (Binance default 0.01%). */
    val fundingBaseline: Double = 0.0001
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
