package com.arc.capital.engine

/**
 * Strategy search with an honest evaluation protocol.
 *  - TRAIN: start .. 2022-12-31 (includes the 2018 and 2022 bear markets)
 *  - VALIDATION: 2023-01-01 .. 2024-12-31
 *  - HOLDOUT: 2025-01-01 .. end. Never used to select anything; only reported for strategies that already passed screening.
 */
object Cutoffs {
    const val TRAIN_END = 1672531200000L   // 2023-01-01T00:00:00Z
    const val VALIDATION_END = 1735689600000L // 2025-01-01T00:00:00Z
}

class ComboResult(
    val trigger: String, val filters: String, val targetR: Double,
    val screen: Metrics, val train: Metrics, val validation: Metrics, val holdout: Metrics,
    val yearsPositive: Int, val yearsTotal: Int, val worstYearR: Double,
    val passedScreen: Boolean,
    val exitTag: String = ""
) {
    val id: String get() = "$trigger | $filters | ${targetR}R$exitTag"
    val screenScore: Double get() = minOf(cap(train.profitFactor), cap(validation.profitFactor))
    private fun cap(x: Double) = if (x.isInfinite()) 5.0 else x
    val holdoutPass: Boolean get() = holdout.trades >= 15 && holdout.profitFactor > 1.1 && holdout.totalReturn > 0
}

class SearchOutput(val tested: Int, val results: List<ComboResult>) {
    val passed get() = results.filter { it.passedScreen }
}

object StrategySearch {
    val targets = listOf(1.0, 1.5, 2.0, 3.0)

    fun firstIndexAtOrAfter(candles: List<Candle>, t: Long): Int {
        var lo = 0; var hi = candles.size
        while (lo < hi) { val mid = (lo + hi) ushr 1; if (candles[mid].time < t) lo = mid + 1 else hi = mid }
        return lo
    }

    fun passesScreen(screen: Metrics, train: Metrics, val_: Metrics, yearsPos: Int, yearsTotal: Int): Boolean =
        screen.trades >= 100 && screen.avgR > 0.10 &&
            train.trades >= 40 && val_.trades >= 15 &&
            train.profitFactor > 1.2 && val_.profitFactor > 1.2 &&
            yearsTotal >= 5 && yearsPos.toDouble() / yearsTotal >= 0.7 &&
            screen.maxDrawdown <= 0.30

    fun run(
        candles: List<Candle>, cfg: BacktestConfig = BacktestConfig(), funding: FundingSeries? = null,
        producer: (SeriesCache, (SetupSet) -> Unit) -> Unit = { sc, f -> Catalogue.forEachSet(sc, f) },
        exits: List<ExitMode> = listOf(ExitMode.FIXED)
    ): SearchOutput {
        val sc = SeriesCache(candles)
        val n = candles.size
        val i1 = firstIndexAtOrAfter(candles, Cutoffs.TRAIN_END)
        val i2 = firstIndexAtOrAfter(candles, Cutoffs.VALIDATION_END)
        val out = ArrayList<ComboResult>()
        var tested = 0
        producer(sc) { set ->
            for (ex in exits) for (r in targets) {
                if (ex == ExitMode.PARTIAL_BE && r <= 1.0) continue
                tested++
                val screen = Backtester.runRange(candles, set.setups, r, cfg, 0, i2, funding, ex)
                val years = Backtester.yearlyR(screen.trades)
                val yPos = years.values.count { it > 0 }
                val worst = years.values.minOrNull() ?: 0.0
                val train = Backtester.runRange(candles, set.setups, r, cfg, 0, i1, funding, ex).metrics
                val valid = Backtester.runRange(candles, set.setups, r, cfg, i1, i2, funding, ex).metrics
                val passed = passesScreen(screen.metrics, train, valid, yPos, years.size)
                val hold = Backtester.runRange(candles, set.setups, r, cfg, i2, n, funding, ex).metrics
                val tag = if (ex == ExitMode.PARTIAL_BE) " +half at 1R, BE" else ""
                out.add(ComboResult(set.trigger, set.filters, r, screen.metrics, train, valid, hold, yPos, years.size, worst, passed, tag))
            }
        }
        return SearchOutput(tested, out)
    }
}
