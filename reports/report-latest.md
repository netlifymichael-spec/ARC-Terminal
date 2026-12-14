# ARC Capital: strategy search on real Binance spot data

Rules: risk 1% of equity per trade (stop distance + fees + slippage included), long and short, leverage up to 25x chosen per trade so liquidation stays at least 2x the stop distance away (size is reduced, the stop is never moved). Fee 0.04% per side, slippage 0.02%. Entry at next bar open; if stop and target are inside one bar the stop counts first.

Protocol: TRAIN = start to 2022-12-31, VALIDATION = 2023 to 2024, HOLDOUT = 2025 onward. A strategy passes screening only with: at least 100 trades, average R above 0.05 after costs, profit factor above 1.1 in BOTH train and validation, profit in at least 60% of calendar years, max drawdown 35% or less. The holdout is shown only for strategies that passed screening and is never used to choose anything.

## BTCUSDT 4h
Data: 20340 candles, 2017-08-17 to 2026-11-30 (9.3 years), missing bars 17 (0.084%), months without file 0, taker-flow data present. Buy and hold: 1270.4%.

Strategies tested: 792. Passed screening: 164. Of those, passed the holdout: 38.

| Strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| Donchian 55 [SL wick] | regime+vol | 3.0R | 107 | 40.2% | 0.55 | 1.85/1.72 | 7/8 | 9.1% | 1.20 | 34 | 4.8% | PASS |
| Donchian 20 [SL wick] | trend+vol | 3.0R | 123 | 36.6% | 0.41 | 1.77/1.65 | 7/8 | 9.6% | 0.89 | 55 | -4.5% | FAIL |
| Donchian 55 [SL wick] | trend+vol | 3.0R | 126 | 38.9% | 0.50 | 1.83/1.61 | 8/8 | 10.5% | 1.15 | 28 | 3.0% | PASS |
| Donchian 20 [SL wick] | regime+vol | 3.0R | 119 | 35.3% | 0.36 | 1.58/1.76 | 6/8 | 11.3% | 0.81 | 50 | -6.9% | FAIL |
| Donchian 55 [SL wick] | regime | 3.0R | 118 | 36.4% | 0.40 | 1.54/1.63 | 7/8 | 11.7% | 1.06 | 37 | 1.7% | FAIL |
| Donchian 55 [SL wick] | trend | 3.0R | 138 | 37.0% | 0.43 | 1.69/1.53 | 7/8 | 10.5% | 1.10 | 29 | 2.0% | FAIL |
| Donchian 55 [SL wick] | trend+rsi | 3.0R | 138 | 37.0% | 0.43 | 1.69/1.53 | 7/8 | 10.5% | 1.10 | 29 | 2.0% | FAIL |
| MACD cross [SL wick] | trend+vol+flow | 1.0R | 176 | 64.8% | 0.27 | 1.50/2.70 | 7/8 | 8.3% | 0.86 | 48 | -3.3% | FAIL |
| Donchian 20 [SL wick] | trend+flow | 3.0R | 148 | 34.5% | 0.33 | 1.49/1.50 | 7/8 | 11.6% | 1.01 | 52 | 0.5% | FAIL |
| Donchian 20 [SL wick] | trend+vol+flow | 3.0R | 130 | 34.6% | 0.34 | 1.49/1.58 | 7/8 | 10.7% | 0.97 | 50 | -1.2% | FAIL |

Highest win rate among strategies with positive average R and 100+ trades: MACD cross [SL wick] | trend+vol+flow | 1.0R at 64.8% (avg R 0.27).

## ETHUSDT 4h
Data: 20340 candles, 2017-08-17 to 2026-11-30 (9.3 years), missing bars 17 (0.084%), months without file 0, taker-flow data present. Buy and hold: 440.8%.

Strategies tested: 784. Passed screening: 67. Of those, passed the holdout: 48.

| Strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| Donchian 55 [SL wick] | vol | 3.0R | 143 | 35.7% | 0.38 | 1.64/1.54 | 5/8 | 13.7% | 1.47 | 43 | 14.0% | PASS |
| Donchian 55 [SL wick] | none | 3.0R | 163 | 34.4% | 0.34 | 1.57/1.48 | 5/8 | 12.5% | 1.64 | 40 | 17.4% | PASS |
| Donchian 55 [SL wick] | trend+vol+flow | 1.0R | 230 | 58.7% | 0.16 | 1.39/1.38 | 6/8 | 8.2% | 1.58 | 58 | 13.4% | PASS |
| BB bounce [SL 2ATR] | trend | 2.0R | 187 | 42.2% | 0.23 | 1.40/1.36 | 6/8 | 12.2% | 1.29 | 47 | 8.4% | PASS |
| Donchian 55 [SL wick] | regime+vol | 3.0R | 132 | 37.9% | 0.49 | 1.81/1.35 | 7/8 | 11.0% | 1.76 | 36 | 18.4% | PASS |
| BB bounce [SL 2ATR] | regime | 2.0R | 184 | 42.4% | 0.24 | 1.42/1.34 | 6/8 | 12.2% | 1.23 | 46 | 6.4% | PASS |
| Donchian 20 [SL wick] | flow | 3.0R | 215 | 31.6% | 0.24 | 1.32/1.46 | 6/8 | 15.8% | 1.45 | 59 | 18.4% | PASS |
| Donchian 55 [SL wick] | trend+vol | 1.0R | 271 | 57.2% | 0.13 | 1.31/1.29 | 7/8 | 8.9% | 1.52 | 67 | 14.4% | PASS |
| Donchian 55 [SL wick] | regime+vol | 1.0R | 212 | 57.5% | 0.13 | 1.29/1.31 | 6/8 | 7.3% | 1.19 | 49 | 4.1% | PASS |
| Donchian 55 [SL 2ATR] | vol | 3.0R | 264 | 33.3% | 0.29 | 1.46/1.28 | 5/8 | 21.2% | 1.17 | 72 | 9.0% | PASS |

Highest win rate among strategies with positive average R and 100+ trades: Volume surge [SL wick] | trend+flow | 1.0R at 60.7% (avg R 0.20).

## Robust across all of BTCUSDT, ETHUSDT (4h)
Same strategy, same parameters, passed screening on every symbol.

**Donchian 55 [SL wick] | vol | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 143 | 35.7% | 0.38 | 1.64/1.54 | 5/8 | 13.7% | 1.47 | 43 | 14.0% | PASS |
| BTCUSDT | 134 | 34.3% | 0.33 | 1.41/1.53 | 6/8 | 12.3% | 1.15 | 28 | 3.0% | PASS |

**Donchian 55 [SL wick] | regime+vol | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 132 | 37.9% | 0.49 | 1.81/1.35 | 7/8 | 11.0% | 1.76 | 36 | 18.4% | PASS |
| BTCUSDT | 107 | 40.2% | 0.55 | 1.85/1.72 | 7/8 | 9.1% | 1.20 | 34 | 4.8% | PASS |

**Donchian 55 [SL wick] | none | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 163 | 34.4% | 0.34 | 1.57/1.48 | 5/8 | 12.5% | 1.64 | 40 | 17.4% | PASS |
| BTCUSDT | 150 | 32.7% | 0.26 | 1.29/1.60 | 6/8 | 13.1% | 1.10 | 29 | 2.0% | FAIL |

**EMA 20/50 cross [SL 2ATR] | trend+flow | 1.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 118 | 57.6% | 0.12 | 1.25/1.37 | 7/8 | 5.5% | 0.94 | 34 | -1.0% | FAIL |
| BTCUSDT | 123 | 61.0% | 0.18 | 1.52/1.42 | 7/8 | 6.7% | 0.80 | 30 | -3.1% | FAIL |

**Donchian 55 [SL wick] | flow | 1.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 288 | 56.3% | 0.11 | 1.24/1.25 | 7/8 | 8.0% | 1.55 | 65 | 14.4% | PASS |
| BTCUSDT | 275 | 56.7% | 0.12 | 1.29/1.21 | 7/8 | 7.2% | 0.80 | 78 | -7.7% | FAIL |

**Donchian 20 [SL wick] | flow | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 215 | 31.6% | 0.24 | 1.32/1.46 | 6/8 | 15.8% | 1.45 | 59 | 18.4% | PASS |
| BTCUSDT | 160 | 30.6% | 0.19 | 1.21/1.70 | 7/8 | 13.9% | 0.79 | 63 | -9.8% | FAIL |

**Donchian 20 [SL wick] | none | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 224 | 31.3% | 0.23 | 1.39/1.24 | 5/8 | 17.7% | 0.96 | 66 | -1.6% | FAIL |
| BTCUSDT | 170 | 30.6% | 0.19 | 1.19/1.91 | 5/8 | 13.3% | 0.93 | 64 | -3.5% | FAIL |

**EMA 20/50 cross [SL 2ATR] | vol | 1.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 126 | 55.6% | 0.09 | 1.19/1.18 | 5/8 | 6.1% | 0.81 | 41 | -4.1% | FAIL |
| BTCUSDT | 107 | 58.9% | 0.14 | 1.36/1.30 | 6/8 | 8.3% | 0.85 | 29 | -2.2% | FAIL |

**Donchian 55 [SL wick] | flow | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 150 | 32.7% | 0.27 | 1.53/1.20 | 6/8 | 11.6% | 2.32 | 35 | 28.2% | PASS |
| BTCUSDT | 139 | 31.7% | 0.22 | 1.31/1.16 | 7/8 | 11.4% | 1.09 | 28 | 1.8% | FAIL |

**Donchian 20 [SL 2ATR] | flow | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 354 | 31.4% | 0.23 | 1.38/1.16 | 6/8 | 20.8% | 1.02 | 87 | 1.3% | FAIL |
| BTCUSDT | 315 | 30.5% | 0.18 | 1.23/1.26 | 5/8 | 22.2% | 1.12 | 102 | 8.3% | PASS |


## BTCUSDT 1h
Data: 81301 candles, 2017-08-17 to 2026-11-30 (9.3 years), missing bars 127 (0.156%), months without file 0, taker-flow data present. Buy and hold: 1283.5%.

Strategies tested: 792. Passed screening: 28. Of those, passed the holdout: 9.

| Strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| Donchian 55 [SL 2ATR] | volatility | 3.0R | 680 | 32.1% | 0.21 | 1.30/1.30 | 6/8 | 20.7% | 0.85 | 214 | -20.5% | FAIL |
| Volume surge [SL wick] | trend+flow | 3.0R | 317 | 32.8% | 0.27 | 1.28/1.59 | 7/8 | 16.6% | 0.89 | 119 | -8.6% | FAIL |
| Volume surge [SL wick] | trend+vol+flow | 3.0R | 317 | 32.8% | 0.27 | 1.28/1.59 | 7/8 | 16.6% | 0.89 | 119 | -8.6% | FAIL |
| Volume surge [SL wick] | trend+flow | 1.5R | 535 | 48.6% | 0.18 | 1.33/1.28 | 7/8 | 14.2% | 0.87 | 193 | -13.3% | FAIL |
| Volume surge [SL wick] | trend+vol+flow | 1.5R | 535 | 48.6% | 0.18 | 1.33/1.28 | 7/8 | 14.2% | 0.87 | 193 | -13.3% | FAIL |
| Volume surge [SL wick] | trend+rsi | 3.0R | 350 | 31.7% | 0.22 | 1.29/1.28 | 6/8 | 16.8% | 0.96 | 124 | -3.2% | FAIL |
| Volume surge [SL wick] | trend+flow | 2.0R | 438 | 41.3% | 0.20 | 1.35/1.27 | 6/8 | 18.0% | 0.99 | 143 | -0.6% | FAIL |
| Volume surge [SL wick] | trend+vol+flow | 2.0R | 438 | 41.3% | 0.20 | 1.35/1.27 | 6/8 | 18.0% | 0.99 | 143 | -0.6% | FAIL |
| Volume surge [SL wick] | trend | 3.0R | 357 | 31.1% | 0.20 | 1.26/1.25 | 6/8 | 16.8% | 1.06 | 134 | 5.0% | FAIL |
| Volume surge [SL wick] | trend+vol | 3.0R | 357 | 31.1% | 0.20 | 1.26/1.25 | 6/8 | 16.8% | 1.06 | 134 | 5.0% | FAIL |

Highest win rate among strategies with positive average R and 100+ trades: BB bounce [SL wick] | trend+vol+flow | 1.0R at 58.4% (avg R 0.06).

## ETHUSDT 1h
Data: 81301 candles, 2017-08-17 to 2026-11-30 (9.3 years), missing bars 127 (0.156%), months without file 0, taker-flow data present. Buy and hold: 452.2%.

Strategies tested: 792. Passed screening: 26. Of those, passed the holdout: 4.

| Strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| EMA 20/50 cross [SL 2ATR] | trend+vol+flow | 1.0R | 261 | 60.2% | 0.14 | 1.31/1.52 | 6/8 | 12.3% | 1.11 | 91 | 4.7% | PASS |
| EMA 20/50 cross [SL 2ATR] | trend+vol+flow | 2.0R | 257 | 41.2% | 0.17 | 1.30/1.30 | 7/8 | 10.2% | 1.04 | 90 | 2.3% | FAIL |
| EMA 20/50 cross [SL 2ATR] | trend+vol+flow | 1.5R | 258 | 48.8% | 0.16 | 1.27/1.39 | 7/8 | 13.0% | 1.10 | 91 | 5.0% | FAIL |
| Donchian 55 [SL 2ATR] | trend+vol | 3.0R | 975 | 30.5% | 0.16 | 1.19/1.18 | 7/8 | 19.6% | 0.88 | 265 | -22.8% | FAIL |
| Donchian 55 [SL 2ATR] | trend | 3.0R | 1013 | 30.2% | 0.15 | 1.18/1.20 | 7/8 | 18.5% | 0.86 | 276 | -28.1% | FAIL |
| Donchian 55 [SL 2ATR] | trend+rsi | 3.0R | 1013 | 30.2% | 0.15 | 1.18/1.20 | 7/8 | 18.5% | 0.86 | 276 | -28.1% | FAIL |
| Volume surge [SL 2ATR] | flow | 3.0R | 927 | 30.2% | 0.15 | 1.17/1.26 | 6/8 | 31.7% | 1.01 | 291 | 1.2% | FAIL |
| Donchian 55 [SL 2ATR] | volatility | 3.0R | 710 | 30.0% | 0.15 | 1.17/1.27 | 7/8 | 16.7% | 1.06 | 201 | 9.9% | FAIL |
| Volume surge [SL 2ATR] | trend+flow | 3.0R | 783 | 30.9% | 0.18 | 1.23/1.17 | 6/8 | 21.1% | 1.01 | 249 | 2.0% | FAIL |
| Volume surge [SL 2ATR] | trend+vol+flow | 3.0R | 783 | 30.9% | 0.18 | 1.23/1.17 | 6/8 | 21.1% | 1.01 | 249 | 2.0% | FAIL |

Highest win rate among strategies with positive average R and 100+ trades: EMA 20/50 cross [SL 2ATR] | trend+vol+flow | 1.0R at 60.2% (avg R 0.14).

## Robust across all of BTCUSDT, ETHUSDT (1h)
Same strategy, same parameters, passed screening on every symbol.

**Donchian 55 [SL 2ATR] | volatility | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 710 | 30.0% | 0.15 | 1.17/1.27 | 7/8 | 16.7% | 1.06 | 201 | 9.9% | FAIL |
| BTCUSDT | 680 | 32.1% | 0.21 | 1.30/1.30 | 6/8 | 20.7% | 0.85 | 214 | -20.5% | FAIL |

**Volume surge [SL 2ATR] | trend+vol+flow | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 783 | 30.9% | 0.18 | 1.23/1.17 | 6/8 | 21.1% | 1.01 | 249 | 2.0% | FAIL |
| BTCUSDT | 719 | 33.4% | 0.26 | 1.35/1.22 | 7/8 | 20.3% | 0.96 | 248 | -6.8% | FAIL |

**Volume surge [SL 2ATR] | trend+flow | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 783 | 30.9% | 0.18 | 1.23/1.17 | 6/8 | 21.1% | 1.01 | 249 | 2.0% | FAIL |
| BTCUSDT | 719 | 33.4% | 0.26 | 1.35/1.22 | 7/8 | 20.3% | 0.96 | 248 | -6.8% | FAIL |

**Volume surge [SL 2ATR] | trend+rsi | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 880 | 30.8% | 0.18 | 1.25/1.12 | 5/8 | 22.7% | 1.10 | 282 | 23.1% | PASS |
| BTCUSDT | 801 | 32.6% | 0.23 | 1.29/1.21 | 7/8 | 20.6% | 1.05 | 287 | 9.9% | FAIL |

**Donchian 55 [SL 2ATR] | regime+vol | 3.0R**

| Symbol | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ETHUSDT | 683 | 30.0% | 0.15 | 1.19/1.12 | 8/8 | 14.9% | 0.88 | 178 | -15.5% | FAIL |
| BTCUSDT | 691 | 29.4% | 0.10 | 1.12/1.11 | 7/8 | 20.8% | 1.01 | 196 | 1.3% | FAIL |


