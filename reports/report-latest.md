# ARC Capital: strategy search stage 2 (confluence + partial exits) on real Binance data

Stage 2 note: the families tested here (volume surge, Donchian, accumulation breakout, EMA, BB squeeze, MACD) were chosen from stage-1 breadth on TRAIN and VALIDATION. The 2025+ holdout was glanced at once in stage 1, so it is no longer fully untouched. The real final test is forward tracking of live signals. Stage-2 luck calibration on zero-edge random coins: 952 tests per coin, 0 to 17 lucky passes per coin, and never a strategy passing on 3 or more of 10 coins. Win rate here counts a trade as a win when net profit is positive, so with the half-at-1R exit a trade that hits +1R and then returns to break-even still counts as a win; read Avg R next to Win.

Rules: risk 1% of equity per trade (stop distance + fees + slippage included), long and short, leverage up to 25x chosen per trade so liquidation stays at least 2x the stop distance away. Fee 0.050% per side, slippage 0.020%, funding from real Binance funding history (0.01% per 8h baseline before it exists). Entry at next bar open; if stop and target are inside one bar the stop counts first.

Protocol: TRAIN = start to 2022-12-31, VALIDATION = 2023 to 2024, HOLDOUT = 2025 onward. Screening needs: 100+ trades, average R above 0.10 after costs, profit factor above 1.2 in BOTH train and validation, profit in 70%+ of calendar years, max drawdown 30% or less. Holdout is shown for strategies that passed screening and never used to choose anything. Breadth = on how many different coins the same strategy passed.

Luck calibration (zero-edge random coins, same ~1,560 tests per coin): 3 to 25 strategies per coin passed screening by pure luck (about 13 on average), but no strategy ever passed on 3 or more of 10 random coins. So a pass on one coin means little. Breadth of 4 or more coins is marked CREDIBLE below. Real coins move together, so even that is not proof.

## 4h

| Coin | First candle | Years | Candles | Missing bars | Buy and hold |
|---|---|---|---|---|---|
| BTC | 2017-08-17 | 9.3 | 20340 | 17 | 1270.4% |
| ETH | 2017-08-17 | 9.3 | 20340 | 17 | 440.8% |
| BNB | 2017-11-06 | 9.1 | 19856 | 16 | 32530.6% |
| XRP | 2018-05-04 | 8.6 | 18787 | 9 | 3.0% |
| ADA | 2018-04-17 | 8.6 | 18890 | 9 | -42.7% |
| LTC | 2017-12-13 | 9.0 | 19634 | 16 | -84.1% |
| TRX | 2018-06-11 | 8.5 | 18559 | 9 | 512.1% |
| LINK | 2019-01-16 | 7.9 | 17249 | 5 | 1749.6% |
| DOGE | 2019-07-05 | 7.4 | 16231 | 2 | 1487.3% |
| SOL | 2020-08-11 | 6.3 | 13817 | 0 | 2383.2% |
| AVAX | 2020-09-22 | 6.2 | 13565 | 0 | 34.1% |

Strategies tested per coin: 1680. Coins with 5.5+ years of data (breadth denominator): 11.

- BTC: passed screening 106, of those holdout PASS 11
- ETH: passed screening 45, of those holdout PASS 38
- BNB: passed screening 32, of those holdout PASS 13
- XRP: passed screening 16, of those holdout PASS 4
- ADA: passed screening 66, of those holdout PASS 36
- LTC: passed screening 9, of those holdout PASS 3
- TRX: passed screening 26, of those holdout PASS 6
- LINK: passed screening 50, of those holdout PASS 23
- DOGE: passed screening 105, of those holdout PASS 95
- SOL: passed screening 77, of those holdout PASS 53
- AVAX: passed screening 29, of those holdout PASS 9

### Strategies that passed screening on the most coins (4h)
| Strategy | Credible | Coins passed | Holdout pass | Avg win | Avg R | Avg trades | Avg max DD | Coins (+ holdout pass, - holdout fail) |
|---|---|---|---|---|---|---|---|---|
| Volume surge [SL 2ATR] / trend / 3.0R | YES | 5 of 11 | 3 | 35.0% | 0.35 | 155 | 11.9% | XRP- SOL+ AVAX- ADA+ LINK+ |
| Volume surge [SL 2ATR] / trend+vol / 3.0R | YES | 5 of 11 | 3 | 35.0% | 0.35 | 155 | 11.9% | XRP- SOL+ AVAX- ADA+ LINK+ |
| Donchian 20 [SL wick] / trend+flow / 3.0R | YES | 5 of 11 | 3 | 32.8% | 0.26 | 130 | 9.8% | SOL+ BTC- AVAX- ADA+ DOGE+ |
| Donchian 20 [SL wick] / trend+vol / 3.0R | YES | 4 of 11 | 3 | 34.6% | 0.33 | 121 | 9.0% | SOL+ BTC- AVAX+ DOGE+ |
| Volume surge [SL 2ATR] / trend / 2.0R | YES | 4 of 11 | 4 | 44.3% | 0.29 | 190 | 8.9% | ETH+ SOL+ AVAX+ ADA+ |
| Volume surge [SL 2ATR] / trend+vol / 2.0R | YES | 4 of 11 | 4 | 44.3% | 0.29 | 190 | 8.9% | ETH+ SOL+ AVAX+ ADA+ |
| Volume surge [SL wick] / trend / 1.0R | YES | 4 of 11 | 4 | 59.4% | 0.16 | 149 | 7.4% | SOL+ AVAX+ LINK+ DOGE+ |
| Volume surge [SL wick] / trend+vol / 1.0R | YES | 4 of 11 | 4 | 59.4% | 0.16 | 149 | 7.4% | SOL+ AVAX+ LINK+ DOGE+ |
| MACD cross [SL 2ATR] + Donchian 20 [SL wick] (within 6 bars) / trend+vol / 1.5R | no | 3 of 11 | 1 | 51.8% | 0.25 | 141 | 10.2% | TRX- BTC- DOGE+ |
| MACD cross [SL 2ATR] + Donchian 20 [SL wick] (within 6 bars) / trend / 1.5R | no | 3 of 11 | 2 | 51.7% | 0.26 | 138 | 9.9% | TRX- SOL+ DOGE+ |
| Donchian 20 [SL wick] + Volume surge [SL wick] (within 3 bars) / trend+vol / 1.0R | no | 3 of 11 | 3 | 60.8% | 0.19 | 120 | 6.6% | SOL+ LINK+ DOGE+ |
| MACD cross [SL 2ATR] + Donchian 20 [SL wick] (within 6 bars) / regime+vol / 2.0R | no | 3 of 11 | 2 | 44.8% | 0.29 | 111 | 8.5% | TRX+ LTC+ BTC- |
| Donchian 20 [SL wick] / trend / 3.0R | no | 3 of 11 | 2 | 33.5% | 0.29 | 140 | 10.3% | SOL+ BTC- DOGE+ |
| Donchian 20 [SL wick] + Volume surge [SL wick] (within 6 bars) / trend / 1.0R | no | 3 of 11 | 3 | 60.9% | 0.19 | 133 | 6.2% | SOL+ LINK+ DOGE+ |
| Donchian 20 [SL wick] + BB squeeze breakout [SL 2ATR] (within 3 bars) / trend / 1.0R | no | 3 of 11 | 1 | 60.5% | 0.18 | 128 | 6.7% | SOL+ AVAX- LINK- |

**Volume surge [SL 2ATR] / trend / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| XRP | 168 | 32.7% | 0.27 | 1.44/1.23 | 7/7 | 13.1% | 0.93 | 64 | -3.3% | FAIL |
| SOL | 118 | 38.1% | 0.48 | 1.57/1.91 | 4/5 | 11.4% | 1.44 | 49 | 14.8% | PASS |
| AVAX | 114 | 40.4% | 0.56 | 2.44/1.52 | 4/5 | 7.3% | 1.07 | 65 | 3.5% | FAIL |
| ADA | 190 | 33.7% | 0.30 | 1.50/1.31 | 6/7 | 13.1% | 1.33 | 72 | 17.6% | PASS |
| LINK | 186 | 30.1% | 0.16 | 1.20/1.34 | 5/6 | 14.9% | 1.11 | 64 | 5.2% | PASS |

**Volume surge [SL 2ATR] / trend+vol / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| XRP | 168 | 32.7% | 0.27 | 1.44/1.23 | 7/7 | 13.1% | 0.93 | 64 | -3.3% | FAIL |
| SOL | 118 | 38.1% | 0.48 | 1.57/1.91 | 4/5 | 11.4% | 1.44 | 49 | 14.8% | PASS |
| AVAX | 114 | 40.4% | 0.56 | 2.44/1.52 | 4/5 | 7.3% | 1.07 | 65 | 3.5% | FAIL |
| ADA | 190 | 33.7% | 0.30 | 1.50/1.31 | 6/7 | 13.1% | 1.33 | 72 | 17.6% | PASS |
| LINK | 186 | 30.1% | 0.16 | 1.20/1.34 | 5/6 | 14.9% | 1.11 | 64 | 5.2% | PASS |

**Donchian 20 [SL wick] / trend+flow / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| SOL | 134 | 32.1% | 0.24 | 1.33/1.28 | 4/5 | 9.5% | 1.43 | 46 | 13.8% | PASS |
| BTC | 148 | 33.8% | 0.30 | 1.44/1.38 | 7/8 | 11.7% | 1.01 | 52 | 0.4% | FAIL |
| AVAX | 111 | 30.6% | 0.16 | 1.32/1.25 | 4/5 | 9.4% | 1.01 | 42 | 0.3% | FAIL |
| ADA | 151 | 33.1% | 0.27 | 1.51/1.26 | 7/7 | 8.7% | 1.31 | 43 | 9.4% | PASS |
| DOGE | 108 | 34.3% | 0.34 | 1.35/1.83 | 5/6 | 9.6% | 1.81 | 45 | 24.7% | PASS |

### Portfolio of the credible strategies (4h)
Strategies chosen from train+validation screening only (breadth 4+ coins, duplicates removed), each traded only on the coins where it passed screening. One shared account: 1% risk per trade of portfolio equity, at most 6 positions open at once, one position per coin. 'In-sample' = entries before 2025 (the strategies were picked on this period, so it flatters them). 'Holdout' = 2025 onward, the honest part.

Strategies: Volume surge [SL 2ATR] / trend / 3.0R [XRP SOL AVAX ADA LINK]; Donchian 20 [SL wick] / trend+flow / 3.0R [SOL BTC AVAX ADA DOGE]; Donchian 20 [SL wick] / trend+vol / 3.0R [SOL BTC AVAX DOGE]; Volume surge [SL 2ATR] / trend / 2.0R [ETH SOL AVAX ADA]; Volume surge [SL wick] / trend / 1.0R [SOL AVAX LINK DOGE]

| Period | Risk per trade | Trades | Win | Avg R | Return | Max DD |
|---|---|---|---|---|---|---|
| In-sample (to 2024) | 1.0% | 1389 | 34.8% | 0.23 | 1950.9% | 26.3% |
| HOLDOUT (2025 on) | 1.0% | 489 | 33.7% | 0.17 | 118.5% | 33.5% |
| In-sample (to 2024) | 2.0% | 1389 | 34.8% | 0.23 | 27829.1% | 49.0% |
| HOLDOUT (2025 on) | 2.0% | 489 | 33.7% | 0.17 | 316.5% | 56.3% |

Return by calendar year at 1% risk: 2017: 4.0%, 2018: 14.9%, 2019: 27.5%, 2020: 96.3%, 2021: 89.4%, 2022: 74.2%, 2023: 97.8%, 2024: 2.4%, 2025: 62.6%, 2026: 38.2%

### Highest win rates with positive edge (4h)
Strategies passing screening, sorted by win rate, best 8 across all coins.

| Coin / strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| DOGE Volume surge [SL 2ATR] + Donchian 55 [SL wick] (within 3 bars) / trend / 1.0R | 101 | 66.3% | 0.30 | 2.16/1.59 | 6/6 | 4.6% | 2.07 | 47 | 17.0% | PASS |
| DOGE Volume surge [SL 2ATR] + Donchian 55 [SL wick] (within 3 bars) / trend+vol / 1.0R | 101 | 66.3% | 0.30 | 2.16/1.59 | 6/6 | 4.6% | 2.07 | 47 | 17.0% | PASS |
| DOGE Donchian 20 [SL wick] + Volume surge [SL wick] (within 3 bars) / trend / 2.0R +half at 1R, BE | 106 | 66.0% | 0.25 | 1.81/1.73 | 5/6 | 3.9% | 2.11 | 42 | 16.3% | PASS |
| DOGE Donchian 20 [SL wick] + Volume surge [SL wick] (within 3 bars) / trend+vol / 2.0R +half at 1R, BE | 106 | 66.0% | 0.22 | 1.72/1.73 | 5/6 | 3.9% | 2.11 | 42 | 16.3% | PASS |
| ADA MACD cross [SL 2ATR] + BB squeeze breakout [SL 2ATR] (within 3 bars) / trend+flow / 1.0R | 102 | 65.7% | 0.27 | 1.97/1.37 | 6/7 | 6.4% | 1.04 | 40 | 0.8% | FAIL |
| ADA MACD cross [SL 2ATR] + BB squeeze breakout [SL 2ATR] (within 3 bars) / trend+flow / 1.5R +half at 1R, BE | 101 | 65.3% | 0.22 | 1.81/1.24 | 6/7 | 6.8% | 0.94 | 36 | -1.1% | FAIL |
| DOGE Donchian 20 [SL wick] + Volume surge [SL wick] (within 6 bars) / trend+vol / 2.0R +half at 1R, BE | 115 | 65.2% | 0.23 | 1.70/1.73 | 5/6 | 4.0% | 1.83 | 44 | 14.0% | PASS |
| SOL Donchian 20 [SL wick] + BB squeeze breakout [SL 2ATR] (within 6 bars) / trend+flow / 1.0R | 109 | 65.1% | 0.27 | 1.66/1.81 | 5/5 | 5.3% | 1.02 | 50 | 0.6% | FAIL |

### Your own strategies (4h)
Shown for every coin, pass or fail. PASS/FAIL in the last column is the holdout (2025 onward).

**EXAMPLE RSI + MACD reversal with trend** (stop: wick, target 2.0R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 2 | 100.0% | 2.02 | inf/inf | 2/2 | 1.4% | 0.00 | 0 | 0.0% | FAIL |
| LTC | 1 | 100.0% | 1.91 | inf/0.00 | 1/1 | 0.4% | 0.00 | 0 | 0.0% | FAIL |
| ETH | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 0 | 0.0% | FAIL |
| XRP | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | inf | 1 | 1.9% | FAIL |
| SOL | 1 | 100.0% | 2.00 | inf/0.00 | 1/1 | 2.2% | 0.00 | 0 | 0.0% | FAIL |
| BTC | 1 | 100.0% | 2.04 | inf/0.00 | 1/1 | 1.4% | 0.00 | 0 | 0.0% | FAIL |
| AVAX | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 0 | 0.0% | FAIL |
| ADA | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 0 | 0.0% | FAIL |
| LINK | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 0 | 0.0% | FAIL |
| BNB | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 0 | 0.0% | FAIL |
| DOGE | 1 | 0.0% | -1.01 | 0.00/0.00 | 0/1 | 2.2% | 0.00 | 0 | 0.0% | FAIL |

Screening passed on 0 of 11 coins.

**EXAMPLE Bollinger bounce with volume** (stop: 1.5 ATR, target 1.5R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 443 | 44.0% | 0.07 | 1.19/0.96 | 4/7 | 17.2% | 1.12 | 123 | 8.4% | PASS |
| LTC | 465 | 41.9% | 0.03 | 1.03/1.05 | 4/8 | 34.5% | 1.06 | 122 | 4.9% | FAIL |
| ETH | 500 | 40.2% | -0.02 | 0.86/1.30 | 3/8 | 39.1% | 1.13 | 123 | 8.5% | PASS |
| XRP | 473 | 43.1% | 0.05 | 1.08/1.10 | 3/7 | 18.8% | 1.07 | 159 | 6.8% | FAIL |
| SOL | 322 | 37.6% | -0.08 | 1.00/0.71 | 2/5 | 31.0% | 1.07 | 130 | 4.8% | FAIL |
| BTC | 484 | 37.4% | -0.10 | 0.79/0.92 | 1/8 | 44.7% | 1.17 | 142 | 13.5% | PASS |
| AVAX | 303 | 34.3% | -0.15 | 0.78/0.72 | 0/5 | 40.5% | 1.17 | 113 | 10.7% | PASS |
| ADA | 485 | 41.2% | 0.01 | 1.04/0.94 | 4/7 | 26.2% | 0.69 | 131 | -23.8% | FAIL |
| LINK | 431 | 37.1% | -0.09 | 0.70/1.18 | 2/6 | 45.0% | 0.87 | 139 | -10.5% | FAIL |
| BNB | 476 | 39.3% | -0.04 | 0.88/0.97 | 2/8 | 36.3% | 1.06 | 125 | 4.1% | FAIL |
| DOGE | 334 | 38.9% | -0.05 | 0.92/0.88 | 2/6 | 23.0% | 0.74 | 143 | -22.0% | FAIL |

Screening passed on 0 of 11 coins.

**EXAMPLE EMA 9/21 cross** (stop: 2.0 ATR, target 2.0R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 274 | 36.1% | 0.05 | 1.18/0.91 | 4/7 | 21.1% | 0.81 | 80 | -9.8% | FAIL |
| LTC | 298 | 36.9% | 0.08 | 0.94/1.64 | 5/8 | 28.2% | 0.93 | 87 | -4.0% | FAIL |
| ETH | 305 | 36.7% | 0.07 | 1.09/1.09 | 5/8 | 11.7% | 0.71 | 104 | -20.1% | FAIL |
| XRP | 258 | 35.3% | 0.04 | 1.07/0.94 | 5/7 | 18.8% | 1.88 | 90 | 54.5% | PASS |
| SOL (screen pass) | 147 | 40.8% | 0.20 | 1.28/1.34 | 5/5 | 7.7% | 0.86 | 87 | -8.3% | FAIL |
| BTC | 281 | 39.1% | 0.14 | 1.20/1.28 | 5/8 | 14.5% | 1.04 | 98 | 2.9% | FAIL |
| AVAX (screen pass) | 181 | 40.9% | 0.20 | 1.27/1.38 | 5/5 | 10.1% | 0.72 | 98 | -19.6% | FAIL |
| ADA | 265 | 35.8% | 0.05 | 1.08/1.05 | 6/7 | 13.0% | 1.32 | 81 | 16.8% | PASS |
| LINK | 250 | 34.8% | 0.02 | 1.18/0.76 | 4/6 | 19.0% | 1.31 | 84 | 17.5% | PASS |
| BNB | 268 | 38.8% | 0.13 | 1.10/1.38 | 6/8 | 11.1% | 1.02 | 77 | 0.8% | FAIL |
| DOGE | 187 | 32.6% | -0.03 | 1.05/0.79 | 2/6 | 14.3% | 0.84 | 79 | -8.8% | FAIL |

Screening passed on 2 of 11 coins.

## 1h

| Coin | First candle | Years | Candles | Missing bars | Buy and hold |
|---|---|---|---|---|---|
| BTC | 2017-08-17 | 9.3 | 81301 | 127 | 1283.5% |
| ETH | 2017-08-17 | 9.3 | 81301 | 127 | 452.2% |
| BNB | 2017-11-06 | 9.1 | 79365 | 120 | 32530.6% |
| XRP | 2018-05-04 | 8.6 | 75097 | 87 | 2.2% |
| ADA | 2018-04-17 | 8.6 | 75509 | 87 | -44.8% |
| LTC | 2017-12-13 | 9.0 | 78477 | 120 | -84.1% |
| TRX | 2018-06-11 | 8.5 | 74182 | 87 | 512.1% |
| LINK | 2019-01-16 | 7.9 | 68955 | 59 | 1718.2% |
| DOGE | 2019-07-05 | 7.4 | 64889 | 43 | 1411.6% |
| SOL | 2020-08-11 | 6.3 | 55247 | 19 | 2358.7% |
| AVAX | 2020-09-22 | 6.2 | 54239 | 19 | 34.9% |

Strategies tested per coin: 1680. Coins with 5.5+ years of data (breadth denominator): 11.

- BTC: passed screening 54, of those holdout PASS 10
- ETH: passed screening 2, of those holdout PASS 0
- BNB: passed screening 5, of those holdout PASS 2
- XRP: passed screening 25, of those holdout PASS 4
- ADA: passed screening 72, of those holdout PASS 5
- LTC: passed screening 12, of those holdout PASS 0
- TRX: passed screening 64, of those holdout PASS 14
- LINK: passed screening 153, of those holdout PASS 51
- DOGE: passed screening 51, of those holdout PASS 11
- SOL: passed screening 187, of those holdout PASS 60
- AVAX: passed screening 148, of those holdout PASS 2

### Strategies that passed screening on the most coins (1h)
| Strategy | Credible | Coins passed | Holdout pass | Avg win | Avg R | Avg trades | Avg max DD | Coins (+ holdout pass, - holdout fail) |
|---|---|---|---|---|---|---|---|---|
| Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 3 bars) / regime+vol / 3.0R | YES | 4 of 11 | 0 | 34.3% | 0.31 | 124 | 10.9% | TRX- AVAX- ADA- LINK- |
| Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 6 bars) / regime+vol / 3.0R | YES | 4 of 11 | 0 | 34.6% | 0.32 | 132 | 11.8% | TRX- AVAX- ADA- LINK- |
| MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend / 3.0R | YES | 4 of 11 | 2 | 35.0% | 0.34 | 226 | 13.3% | SOL+ AVAX- ADA- DOGE+ |
| MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend+vol / 3.0R | YES | 4 of 11 | 2 | 34.6% | 0.33 | 219 | 12.4% | SOL+ AVAX- ADA- DOGE+ |
| EMA 20/50 cross [SL 2ATR] + Volume surge [SL 2ATR] (within 3 bars) / trend+vol / 3.0R | YES | 4 of 11 | 1 | 34.2% | 0.29 | 147 | 11.7% | LTC- SOL- ADA- LINK+ |
| EMA 20/50 cross [SL 2ATR] + Volume surge [SL wick] (within 6 bars) / trend+flow / 3.0R | YES | 4 of 11 | 2 | 34.0% | 0.30 | 130 | 10.2% | XRP+ SOL+ AVAX- LINK- |
| MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / regime+vol / 3.0R | YES | 4 of 11 | 2 | 33.0% | 0.26 | 210 | 12.5% | ETH- AVAX- ADA+ DOGE+ |
| MACD cross [SL 2ATR] + Volume surge [SL wick] (within 6 bars) / trend+flow / 3.0R | YES | 4 of 11 | 0 | 33.4% | 0.28 | 252 | 12.3% | SOL- BTC- AVAX- ADA- |
| MACD cross [SL 2ATR] + Volume surge [SL 2ATR] (within 6 bars) / trend+flow / 3.0R | YES | 4 of 11 | 1 | 33.6% | 0.27 | 357 | 18.7% | SOL+ BTC- AVAX- LINK- |
| Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 3 bars) / regime+vol / 1.5R | YES | 4 of 11 | 1 | 50.2% | 0.21 | 145 | 9.0% | TRX+ AVAX- LINK- DOGE- |
| Accumulation/distribution breakout [SL range] / regime+vol / 3.0R | YES | 4 of 11 | 0 | 32.8% | 0.25 | 181 | 13.8% | TRX- SOL- BTC- ADA- |
| Donchian 20 [SL wick] + Accumulation/distribution breakout [SL range] (within 3 bars) / regime+vol / 3.0R | YES | 4 of 11 | 0 | 32.8% | 0.24 | 182 | 13.8% | TRX- SOL- BTC- ADA- |
| Volume surge [SL wick] / trend / 3.0R | YES | 4 of 11 | 0 | 32.0% | 0.22 | 344 | 16.8% | SOL- BTC- AVAX- BNB- |
| Volume surge [SL wick] / trend+vol / 3.0R | YES | 4 of 11 | 0 | 32.0% | 0.22 | 344 | 16.8% | SOL- BTC- AVAX- BNB- |
| EMA 20/50 cross [SL 2ATR] + Donchian 20 [SL wick] (within 6 bars) / regime+vol / 2.0R | no | 3 of 11 | 0 | 45.2% | 0.29 | 132 | 10.2% | TRX- SOL- LINK- |

**Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 3 bars) / regime+vol / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 132 | 35.6% | 0.34 | 1.43/1.60 | 5/7 | 9.3% | 1.08 | 41 | 2.2% | FAIL |
| AVAX | 103 | 36.9% | 0.40 | 1.57/1.65 | 4/5 | 8.4% | 0.42 | 40 | -18.9% | FAIL |
| ADA | 140 | 32.9% | 0.27 | 1.42/1.34 | 6/7 | 11.2% | 1.02 | 41 | 0.6% | FAIL |
| LINK | 122 | 32.0% | 0.24 | 1.29/1.48 | 5/6 | 14.8% | 0.65 | 43 | -11.5% | FAIL |

**Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 6 bars) / regime+vol / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 137 | 35.0% | 0.31 | 1.41/1.50 | 5/7 | 9.3% | 1.01 | 43 | 0.2% | FAIL |
| AVAX | 108 | 37.0% | 0.41 | 1.56/1.68 | 4/5 | 9.4% | 0.48 | 41 | -16.7% | FAIL |
| ADA | 154 | 33.8% | 0.31 | 1.49/1.29 | 6/7 | 12.1% | 1.08 | 43 | 2.5% | FAIL |
| LINK | 129 | 32.6% | 0.26 | 1.35/1.42 | 5/6 | 16.5% | 0.63 | 44 | -12.4% | FAIL |

**MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| SOL | 177 | 38.4% | 0.48 | 1.93/1.52 | 5/5 | 9.2% | 1.10 | 85 | 6.5% | PASS |
| AVAX | 209 | 36.8% | 0.42 | 1.78/1.44 | 5/5 | 12.1% | 0.77 | 86 | -15.3% | FAIL |
| ADA | 288 | 31.9% | 0.22 | 1.23/1.51 | 6/7 | 18.3% | 1.01 | 99 | 0.6% | FAIL |
| DOGE | 233 | 32.6% | 0.24 | 1.38/1.32 | 5/6 | 13.6% | 1.29 | 92 | 20.8% | PASS |

### Portfolio of the credible strategies (1h)
Strategies chosen from train+validation screening only (breadth 4+ coins, duplicates removed), each traded only on the coins where it passed screening. One shared account: 1% risk per trade of portfolio equity, at most 6 positions open at once, one position per coin. 'In-sample' = entries before 2025 (the strategies were picked on this period, so it flatters them). 'Holdout' = 2025 onward, the honest part.

Strategies: Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 3 bars) / regime+vol / 3.0R [TRX AVAX ADA LINK]; Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 6 bars) / regime+vol / 3.0R [TRX AVAX ADA LINK]; MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend / 3.0R [SOL AVAX ADA DOGE]; MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend+vol / 3.0R [SOL AVAX ADA DOGE]; EMA 20/50 cross [SL 2ATR] + Volume surge [SL 2ATR] (within 3 bars) / trend+vol / 3.0R [LTC SOL ADA LINK]; EMA 20/50 cross [SL 2ATR] + Volume surge [SL wick] (within 6 bars) / trend+flow / 3.0R [XRP SOL AVAX LINK]; MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / regime+vol / 3.0R [ETH AVAX ADA DOGE]; MACD cross [SL 2ATR] + Volume surge [SL wick] (within 6 bars) / trend+flow / 3.0R [SOL BTC AVAX ADA]

| Period | Risk per trade | Trades | Win | Avg R | Return | Max DD |
|---|---|---|---|---|---|---|
| In-sample (to 2024) | 1.0% | 2210 | 32.7% | 0.25 | 16844.0% | 30.5% |
| HOLDOUT (2025 on) | 1.0% | 808 | 26.0% | -0.01 | -17.7% | 53.0% |
| In-sample (to 2024) | 2.0% | 2210 | 32.7% | 0.25 | 1425289.5% | 52.3% |
| HOLDOUT (2025 on) | 2.0% | 808 | 26.0% | -0.01 | -45.4% | 81.4% |

Return by calendar year at 1% risk: 2017: 15.0%, 2018: 29.1%, 2019: 78.5%, 2020: 73.0%, 2021: 189.3%, 2022: 135.5%, 2023: 157.2%, 2024: 116.9%, 2025: -8.5%, 2026: -14.9%

### Highest win rates with positive edge (1h)
Strategies passing screening, sorted by win rate, best 8 across all coins.

| Coin / strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| SOL MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend / 3.0R +half at 1R, BE | 223 | 65.0% | 0.27 | 2.00/1.54 | 5/5 | 5.9% | 0.94 | 114 | -3.2% | FAIL |
| AVAX EMA 20/50 cross [SL 2ATR] + MACD cross [SL 2ATR] (within 6 bars) / trend / 1.0R | 151 | 64.9% | 0.25 | 1.74/1.65 | 5/5 | 5.8% | 0.65 | 68 | -12.4% | FAIL |
| AVAX EMA 20/50 cross [SL 2ATR] + MACD cross [SL 2ATR] (within 6 bars) / trend / 1.5R +half at 1R, BE | 151 | 64.9% | 0.22 | 1.68/1.59 | 4/5 | 8.4% | 0.58 | 68 | -15.0% | FAIL |
| AVAX EMA 20/50 cross [SL 2ATR] + MACD cross [SL 2ATR] (within 6 bars) / trend / 2.0R +half at 1R, BE | 151 | 64.9% | 0.26 | 1.71/1.77 | 4/5 | 8.5% | 0.60 | 68 | -14.2% | FAIL |
| SOL MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend+vol / 3.0R +half at 1R, BE | 213 | 64.8% | 0.26 | 2.02/1.44 | 5/5 | 6.1% | 1.01 | 110 | 0.7% | FAIL |
| AVAX EMA 20/50 cross [SL 2ATR] + MACD cross [SL 2ATR] (within 6 bars) / trend / 3.0R +half at 1R, BE | 150 | 64.7% | 0.24 | 1.73/1.64 | 4/5 | 9.1% | 0.61 | 67 | -13.7% | FAIL |
| SOL MACD cross [SL 2ATR] + Volume surge [SL wick] (within 3 bars) / trend+vol / 1.5R +half at 1R, BE | 260 | 63.5% | 0.20 | 1.66/1.41 | 5/5 | 7.2% | 1.03 | 124 | 1.9% | FAIL |
| DOGE Donchian 55 [SL wick] + Accumulation/distribution breakout [SL range] (within 6 bars) / regime+vol / 1.0R | 147 | 63.3% | 0.23 | 1.49/1.88 | 6/6 | 6.2% | 0.98 | 61 | -0.5% | FAIL |

### Your own strategies (1h)
Shown for every coin, pass or fail. PASS/FAIL in the last column is the holdout (2025 onward).

**EXAMPLE RSI + MACD reversal with trend** (stop: wick, target 2.0R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 3 | 66.7% | 0.64 | 0.00/inf | 1/2 | 2.4% | 0.00 | 2 | -1.9% | FAIL |
| LTC | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 0 | 0.0% | FAIL |
| ETH | 2 | 50.0% | 0.45 | inf/0.00 | 1/2 | 1.1% | 0.00 | 0 | 0.0% | FAIL |
| XRP | 1 | 100.0% | 1.94 | inf/0.00 | 1/1 | 0.7% | 0.00 | 1 | -1.0% | FAIL |
| SOL | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 2 | -1.6% | FAIL |
| BTC | 2 | 0.0% | -1.00 | 0.00/0.00 | 0/2 | 2.1% | 0.00 | 0 | 0.0% | FAIL |
| AVAX | 2 | 0.0% | -0.99 | 0.00/0.00 | 0/2 | 2.6% | 0.00 | 0 | 0.0% | FAIL |
| ADA | 1 | 100.0% | 2.06 | 0.00/inf | 1/1 | 0.9% | 0.00 | 1 | -1.0% | FAIL |
| LINK | 0 | 0.0% | 0.00 | 0.00/0.00 | 0/0 | 0.0% | 0.00 | 1 | -1.0% | FAIL |
| BNB | 1 | 100.0% | 2.02 | inf/0.00 | 1/1 | 0.7% | 0.00 | 0 | 0.0% | FAIL |
| DOGE | 1 | 0.0% | -1.02 | 0.00/0.00 | 0/1 | 2.4% | 0.00 | 1 | -1.0% | FAIL |

Screening passed on 0 of 11 coins.

**EXAMPLE Bollinger bounce with volume** (stop: 1.5 ATR, target 1.5R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 1715 | 37.6% | -0.13 | 0.71/0.81 | 0/7 | 91.1% | 0.78 | 512 | -54.8% | FAIL |
| LTC | 1877 | 38.5% | -0.09 | 0.81/0.85 | 1/8 | 85.1% | 0.89 | 509 | -27.7% | FAIL |
| ETH | 2056 | 37.9% | -0.11 | 0.77/0.90 | 1/8 | 92.3% | 0.90 | 522 | -27.4% | FAIL |
| XRP | 1887 | 38.5% | -0.09 | 0.84/0.82 | 0/7 | 85.9% | 0.97 | 560 | -10.2% | FAIL |
| SOL | 1293 | 36.5% | -0.13 | 0.75/0.79 | 0/5 | 83.6% | 0.77 | 515 | -52.6% | FAIL |
| BTC | 2116 | 37.1% | -0.14 | 0.66/0.80 | 0/8 | 96.2% | 0.69 | 545 | -64.8% | FAIL |
| AVAX | 1197 | 36.2% | -0.13 | 0.81/0.75 | 1/5 | 84.0% | 0.90 | 505 | -23.8% | FAIL |
| ADA | 2015 | 36.4% | -0.13 | 0.78/0.74 | 0/7 | 94.7% | 0.96 | 544 | -12.5% | FAIL |
| LINK | 1743 | 35.6% | -0.15 | 0.73/0.83 | 0/6 | 93.7% | 0.94 | 523 | -16.5% | FAIL |
| BNB | 1928 | 36.1% | -0.15 | 0.72/0.80 | 1/8 | 96.3% | 0.77 | 511 | -53.3% | FAIL |
| DOGE | 1497 | 37.9% | -0.10 | 0.81/0.83 | 1/6 | 82.5% | 0.86 | 516 | -33.7% | FAIL |

Screening passed on 0 of 11 coins.

**EXAMPLE EMA 9/21 cross** (stop: 2.0 ATR, target 2.0R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 1085 | 36.2% | 0.01 | 1.01/1.01 | 4/7 | 41.3% | 0.80 | 392 | -43.6% | FAIL |
| LTC | 1172 | 34.2% | -0.02 | 0.96/0.94 | 2/8 | 53.8% | 0.80 | 361 | -39.5% | FAIL |
| ETH | 1205 | 34.6% | -0.02 | 0.96/0.97 | 4/8 | 53.8% | 0.88 | 360 | -24.7% | FAIL |
| XRP | 1028 | 33.5% | -0.05 | 0.89/0.96 | 3/7 | 55.6% | 1.04 | 285 | 8.2% | FAIL |
| SOL | 763 | 34.5% | -0.00 | 1.00/0.95 | 3/5 | 33.2% | 1.02 | 350 | 4.2% | FAIL |
| BTC | 1187 | 32.6% | -0.08 | 0.86/0.85 | 1/8 | 71.3% | 0.86 | 355 | -28.8% | FAIL |
| AVAX | 727 | 34.7% | 0.00 | 1.09/0.88 | 3/5 | 35.8% | 0.96 | 358 | -10.0% | FAIL |
| ADA | 1063 | 36.3% | 0.04 | 1.10/0.98 | 4/7 | 24.5% | 0.91 | 375 | -21.9% | FAIL |
| LINK | 992 | 35.3% | 0.02 | 1.03/0.96 | 4/6 | 31.0% | 0.70 | 358 | -50.6% | FAIL |
| BNB | 1129 | 36.0% | 0.03 | 1.06/0.90 | 4/8 | 46.3% | 0.73 | 352 | -46.3% | FAIL |
| DOGE | 854 | 33.6% | -0.03 | 0.87/0.99 | 2/6 | 48.5% | 1.00 | 347 | 0.3% | FAIL |

Screening passed on 0 of 11 coins.

