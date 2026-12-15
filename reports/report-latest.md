# ARC Capital: strategy search v3 on real Binance data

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

Strategies tested per coin: 2100. Coins with 5.5+ years of data (breadth denominator): 11.

- BTC: passed screening 95, of those holdout PASS 22
- ETH: passed screening 30, of those holdout PASS 21
- BNB: passed screening 63, of those holdout PASS 22
- XRP: passed screening 62, of those holdout PASS 23
- ADA: passed screening 106, of those holdout PASS 44
- LTC: passed screening 9, of those holdout PASS 0
- TRX: passed screening 33, of those holdout PASS 15
- LINK: passed screening 44, of those holdout PASS 16
- DOGE: passed screening 101, of those holdout PASS 77
- SOL: passed screening 191, of those holdout PASS 112
- AVAX: passed screening 130, of those holdout PASS 19

### Strategies that passed screening on the most coins (4h)
| Strategy | Credible | Coins passed | Holdout pass | Avg win | Avg R | Avg trades | Avg max DD | Coins (+ holdout pass, - holdout fail) |
|---|---|---|---|---|---|---|---|---|
| Volume surge [SL 2ATR] / trend / 3.0R | YES | 5 of 11 | 3 | 35.0% | 0.35 | 155 | 11.9% | XRP- SOL+ AVAX- ADA+ LINK+ |
| Volume surge [SL 2ATR] / trend+vol / 3.0R | YES | 5 of 11 | 3 | 35.0% | 0.35 | 155 | 11.9% | XRP- SOL+ AVAX- ADA+ LINK+ |
| Donchian 20 [SL wick] / trend+flow / 3.0R | YES | 5 of 11 | 3 | 32.8% | 0.26 | 130 | 9.8% | SOL+ BTC- AVAX- ADA+ DOGE+ |
| Volume surge [SL 2ATR] / trend+accum / 3.0R | YES | 4 of 11 | 3 | 35.9% | 0.39 | 141 | 11.2% | SOL+ AVAX- ADA+ LINK+ |
| Donchian 20 [SL wick] / trend+vol / 3.0R | YES | 4 of 11 | 3 | 34.6% | 0.33 | 121 | 9.0% | SOL+ BTC- AVAX+ DOGE+ |
| EMA 20/50 cross [SL 2ATR] / accum / 1.0R | YES | 4 of 11 | 1 | 59.4% | 0.16 | 139 | 6.9% | XRP- SOL+ AVAX- ADA- |
| Volume surge [SL 2ATR] / trend / 2.0R | YES | 4 of 11 | 4 | 44.3% | 0.29 | 190 | 8.9% | ETH+ SOL+ AVAX+ ADA+ |
| Volume surge [SL 2ATR] / trend+vol / 2.0R | YES | 4 of 11 | 4 | 44.3% | 0.29 | 190 | 8.9% | ETH+ SOL+ AVAX+ ADA+ |
| Volume surge [SL wick] / trend+rsi / 1.0R | YES | 4 of 11 | 4 | 59.8% | 0.17 | 138 | 6.9% | SOL+ AVAX+ LINK+ DOGE+ |
| Volume surge [SL wick] / trend+obv / 1.0R | YES | 4 of 11 | 4 | 58.6% | 0.15 | 153 | 8.2% | SOL+ ADA+ LINK+ DOGE+ |
| Volume surge [SL wick] / trend / 1.0R | YES | 4 of 11 | 4 | 59.4% | 0.16 | 149 | 7.4% | SOL+ AVAX+ LINK+ DOGE+ |
| Volume surge [SL wick] / trend+vol / 1.0R | YES | 4 of 11 | 4 | 59.4% | 0.16 | 149 | 7.4% | SOL+ AVAX+ LINK+ DOGE+ |
| MACD cross [SL 2ATR] / trend+accum / 3.0R | YES | 4 of 11 | 0 | 33.8% | 0.29 | 176 | 11.2% | LTC- AVAX- ADA- DOGE- |
| Volume surge [SL wick] / none / 2.0R | YES | 4 of 11 | 1 | 42.4% | 0.24 | 141 | 10.8% | TRX- XRP- SOL+ AVAX- |
| Volume surge [SL wick] / vol / 2.0R | YES | 4 of 11 | 1 | 42.4% | 0.24 | 141 | 10.8% | TRX- XRP- SOL+ AVAX- |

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

### Highest win rates with positive edge (4h)
Strategies passing screening, sorted by win rate, best 8 across all coins.

| Coin / strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ADA EMA 20/50 cross [SL 2ATR] / trend+obv / 1.0R | 103 | 66.0% | 0.29 | 1.81/1.92 | 7/7 | 4.3% | 1.03 | 46 | 0.6% | FAIL |
| BTC MACD cross [SL wick] / trend+vol+flow / 1.0R | 176 | 64.8% | 0.25 | 1.46/2.58 | 6/8 | 8.4% | 0.85 | 48 | -3.6% | FAIL |
| AVAX BB squeeze breakout [SL 2ATR] / trend+obv / 1.0R | 127 | 64.6% | 0.25 | 2.00/1.47 | 5/5 | 6.5% | 1.05 | 68 | 1.7% | FAIL |
| ADA EMA 20/50 cross [SL 2ATR] / trend+accum / 1.0R | 104 | 64.4% | 0.26 | 1.82/1.55 | 6/7 | 6.4% | 1.26 | 47 | 5.5% | PASS |
| AVAX BB squeeze breakout [SL 2ATR] / regime / 1.0R | 111 | 64.0% | 0.23 | 1.88/1.44 | 5/5 | 6.4% | 1.00 | 58 | 0.1% | FAIL |
| AVAX BB squeeze breakout [SL 2ATR] / regime+vol / 1.0R | 111 | 64.0% | 0.23 | 1.88/1.44 | 5/5 | 6.4% | 1.00 | 58 | 0.1% | FAIL |
| DOGE Donchian 55 [SL wick] / trend+vol+flow / 1.0R | 124 | 63.7% | 0.25 | 1.96/1.51 | 5/6 | 5.2% | 1.51 | 54 | 11.4% | PASS |
| ADA EMA 20/50 cross [SL 2ATR] / trend / 1.0R | 129 | 63.6% | 0.24 | 1.79/1.40 | 6/7 | 6.4% | 1.28 | 52 | 6.5% | PASS |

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

Strategies tested per coin: 2100. Coins with 5.5+ years of data (breadth denominator): 11.

- BTC: passed screening 15, of those holdout PASS 1
- ETH: passed screening 5, of those holdout PASS 1
- BNB: passed screening 4, of those holdout PASS 0
- XRP: passed screening 12, of those holdout PASS 5
- ADA: passed screening 14, of those holdout PASS 3
- LTC: passed screening 6, of those holdout PASS 3
- TRX: passed screening 6, of those holdout PASS 2
- LINK: passed screening 14, of those holdout PASS 8
- DOGE: passed screening 8, of those holdout PASS 2
- SOL: passed screening 90, of those holdout PASS 31
- AVAX: passed screening 87, of those holdout PASS 14

### Strategies that passed screening on the most coins (1h)
| Strategy | Credible | Coins passed | Holdout pass | Avg win | Avg R | Avg trades | Avg max DD | Coins (+ holdout pass, - holdout fail) |
|---|---|---|---|---|---|---|---|---|
| Accumulation/distribution breakout [SL range] / volatility / 3.0R | YES | 5 of 11 | 3 | 32.4% | 0.26 | 127 | 13.3% | TRX+ ETH- SOL- LINK+ DOGE+ |
| Accumulation/distribution breakout [SL range] / volatility / 2.0R | YES | 4 of 11 | 4 | 42.2% | 0.23 | 152 | 12.4% | TRX+ SOL+ LINK+ DOGE+ |
| EMA 20/50 cross [SL 2ATR] / trend+vol+flow / 2.0R | YES | 4 of 11 | 1 | 41.3% | 0.17 | 222 | 9.6% | LTC- ETH- XRP- SOL+ |
| Accumulation/distribution breakout [SL range] / regime / 3.0R | YES | 4 of 11 | 0 | 32.8% | 0.25 | 181 | 13.8% | TRX- SOL- BTC- ADA- |
| Accumulation/distribution breakout [SL range] / regime+vol / 3.0R | YES | 4 of 11 | 0 | 32.8% | 0.25 | 181 | 13.8% | TRX- SOL- BTC- ADA- |
| Volume surge [SL wick] / trend+vol / 3.0R | YES | 4 of 11 | 0 | 32.0% | 0.22 | 344 | 16.8% | SOL- BTC- AVAX- BNB- |
| Volume surge [SL wick] / trend / 3.0R | YES | 4 of 11 | 0 | 32.0% | 0.22 | 344 | 16.8% | SOL- BTC- AVAX- BNB- |
| EMA 20/50 cross [SL 2ATR] / regime+vol / 2.0R | no | 3 of 11 | 1 | 44.4% | 0.27 | 114 | 7.6% | SOL+ AVAX- LINK- |
| EMA 20/50 cross [SL 2ATR] / trend+vol+flow / 3.0R | no | 3 of 11 | 1 | 34.3% | 0.30 | 169 | 12.2% | LTC- SOL+ AVAX- |
| Volume surge [SL wick] / trend+rsi / 3.0R | no | 3 of 11 | 0 | 32.5% | 0.24 | 321 | 14.2% | SOL- BTC- AVAX- |
| Accumulation/distribution breakout [SL range] / volatility / 1.5R | no | 3 of 11 | 2 | 47.0% | 0.15 | 171 | 9.4% | LTC+ XRP- SOL+ |
| Accumulation/distribution breakout [SL range] / regime+vol / 2.0R | no | 3 of 11 | 0 | 40.6% | 0.17 | 194 | 12.4% | TRX- AVAX- LINK- |
| Accumulation/distribution breakout [SL range] / regime / 2.0R | no | 3 of 11 | 0 | 40.6% | 0.17 | 194 | 12.4% | TRX- AVAX- LINK- |
| EMA 20/50 cross [SL wick] / regime / 3.0R | no | 2 of 11 | 1 | 36.2% | 0.38 | 191 | 12.2% | SOL+ AVAX- |
| EMA 20/50 cross [SL wick] / regime / 2.0R | no | 2 of 11 | 0 | 44.2% | 0.27 | 198 | 8.7% | SOL- AVAX- |

**Accumulation/distribution breakout [SL range] / volatility / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 123 | 32.5% | 0.24 | 1.22/1.74 | 6/7 | 17.4% | 1.37 | 36 | 9.4% | PASS |
| ETH | 162 | 31.5% | 0.22 | 1.34/1.30 | 6/8 | 9.1% | 1.04 | 42 | 1.3% | FAIL |
| SOL | 106 | 33.0% | 0.29 | 1.27/1.50 | 5/5 | 9.8% | 0.95 | 48 | -1.8% | FAIL |
| LINK | 130 | 31.5% | 0.23 | 1.31/1.46 | 5/6 | 15.2% | 1.24 | 51 | 8.5% | PASS |
| DOGE | 117 | 33.3% | 0.30 | 1.23/1.81 | 5/6 | 15.1% | 1.19 | 31 | 4.2% | PASS |

**Accumulation/distribution breakout [SL range] / volatility / 2.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 162 | 42.6% | 0.23 | 1.31/1.50 | 5/7 | 18.6% | 1.17 | 43 | 4.4% | PASS |
| SOL | 133 | 42.9% | 0.26 | 1.50/1.41 | 5/5 | 9.6% | 1.27 | 62 | 11.0% | PASS |
| LINK | 164 | 40.2% | 0.18 | 1.25/1.36 | 6/6 | 11.5% | 1.15 | 60 | 5.7% | PASS |
| DOGE | 149 | 43.0% | 0.25 | 1.40/1.48 | 6/6 | 9.9% | 1.76 | 48 | 21.1% | PASS |

**EMA 20/50 cross [SL 2ATR] / trend+vol+flow / 2.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| LTC | 262 | 40.8% | 0.16 | 1.28/1.23 | 6/8 | 8.8% | 1.02 | 72 | 0.8% | FAIL |
| ETH | 257 | 41.2% | 0.15 | 1.26/1.27 | 7/8 | 10.4% | 1.02 | 90 | 1.0% | FAIL |
| XRP | 232 | 42.2% | 0.19 | 1.28/1.39 | 7/7 | 9.3% | 0.59 | 68 | -18.7% | FAIL |
| SOL | 139 | 41.0% | 0.17 | 1.33/1.23 | 4/5 | 10.1% | 1.16 | 64 | 6.4% | PASS |

### Highest win rates with positive edge (1h)
Strategies passing screening, sorted by win rate, best 8 across all coins.

| Coin / strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| AVAX EMA 20/50 cross [SL 2ATR] / regime+vol / 1.0R | 103 | 62.1% | 0.19 | 1.58/1.42 | 4/5 | 3.9% | 0.52 | 48 | -13.2% | FAIL |
| AVAX EMA 20/50 cross [SL 2ATR] / regime / 1.0R | 212 | 60.4% | 0.16 | 1.55/1.27 | 4/5 | 10.2% | 0.64 | 109 | -19.8% | FAIL |
| ETH EMA 20/50 cross [SL 2ATR] / trend+vol+flow / 1.0R | 261 | 60.2% | 0.13 | 1.27/1.45 | 6/8 | 12.7% | 1.08 | 91 | 3.4% | FAIL |
| XRP RSI+MACD reversal [SL wick] / trend+vol+flow / 1.0R | 136 | 59.6% | 0.12 | 1.26/1.36 | 5/7 | 6.1% | 1.75 | 53 | 13.8% | PASS |
| ADA RSI divergence [SL pivot wick] / vol / 1.0R | 113 | 58.4% | 0.12 | 1.21/1.43 | 5/7 | 9.6% | 1.09 | 39 | 1.6% | FAIL |
| AVAX EMA 20/50 cross [SL wick] / trend+vol+flow / 1.0R | 116 | 57.8% | 0.11 | 1.22/1.32 | 5/5 | 4.5% | 0.50 | 49 | -15.1% | FAIL |
| AVAX Accumulation/distribution breakout [SL range] / volatility / 1.0R | 164 | 57.3% | 0.12 | 1.31/1.25 | 5/5 | 9.1% | 1.17 | 78 | 5.9% | PASS |
| AVAX EMA 20/50 cross [SL 2ATR] / regime / 1.5R | 208 | 51.9% | 0.24 | 1.63/1.40 | 4/5 | 10.1% | 0.75 | 107 | -16.0% | FAIL |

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

## 15m

| Coin | First candle | Years | Candles | Missing bars | Buy and hold |
|---|---|---|---|---|---|
| BTC | 2017-08-17 | 9.3 | 325150 | 561 | 1298.9% |
| ETH | 2017-08-17 | 9.3 | 325150 | 561 | 458.9% |
| BNB | 2017-11-06 | 9.1 | 317403 | 533 | 32530.6% |
| XRP | 2018-05-04 | 8.6 | 300348 | 388 | 1.4% |
| ADA | 2018-04-17 | 8.6 | 301996 | 388 | -44.9% |
| LTC | 2017-12-13 | 9.0 | 313851 | 534 | -84.8% |
| TRX | 2018-06-11 | 8.5 | 296686 | 388 | 512.6% |
| LINK | 2019-01-16 | 7.9 | 275787 | 269 | 1678.9% |
| DOGE | 2019-07-05 | 7.4 | 259527 | 201 | 1433.1% |
| SOL | 2020-08-11 | 6.3 | 220971 | 93 | 2192.5% |
| AVAX | 2020-09-22 | 6.2 | 216937 | 93 | 22.0% |

Strategies tested per coin: 2120. Coins with 5.5+ years of data (breadth denominator): 11.

- BTC: passed screening 0, of those holdout PASS 0
- ETH: passed screening 0, of those holdout PASS 0
- BNB: passed screening 0, of those holdout PASS 0
- XRP: passed screening 0, of those holdout PASS 0
- ADA: passed screening 3, of those holdout PASS 2
- LTC: passed screening 0, of those holdout PASS 0
- TRX: passed screening 0, of those holdout PASS 0
- LINK: passed screening 0, of those holdout PASS 0
- DOGE: passed screening 1, of those holdout PASS 0
- SOL: passed screening 0, of those holdout PASS 0
- AVAX: passed screening 1, of those holdout PASS 0

### Strategies that passed screening on the most coins (15m)
| Strategy | Credible | Coins passed | Holdout pass | Avg win | Avg R | Avg trades | Avg max DD | Coins (+ holdout pass, - holdout fail) |
|---|---|---|---|---|---|---|---|---|
| Volume surge [SL 2ATR] / sr+stretch / 2.0R | no | 1 of 11 | 0 | 42.4% | 0.18 | 205 | 10.6% | DOGE- |
| RSI divergence [SL pivot wick] / regime+vol / 2.0R | no | 1 of 11 | 1 | 43.9% | 0.20 | 132 | 9.9% | ADA+ |
| EMA 20/50 cross [SL wick] / trend+vol+flow / 3.0R | no | 1 of 11 | 0 | 30.8% | 0.17 | 464 | 28.5% | AVAX- |
| RSI divergence [SL pivot wick] / regime+vol / 3.0R | no | 1 of 11 | 1 | 32.3% | 0.18 | 130 | 11.8% | ADA+ |
| RSI divergence [SL pivot wick] / trend+accum / 3.0R | no | 1 of 11 | 0 | 32.9% | 0.21 | 322 | 20.9% | ADA- |

**Volume surge [SL 2ATR] / sr+stretch / 2.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| DOGE | 205 | 42.4% | 0.18 | 1.28/1.32 | 6/6 | 10.6% | 0.92 | 65 | -3.2% | FAIL |

**RSI divergence [SL pivot wick] / regime+vol / 2.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ADA | 132 | 43.9% | 0.20 | 1.24/1.65 | 5/7 | 9.9% | 1.21 | 48 | 6.1% | PASS |

**EMA 20/50 cross [SL wick] / trend+vol+flow / 3.0R**, per coin

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| AVAX | 464 | 30.8% | 0.17 | 1.24/1.23 | 4/5 | 28.5% | 0.83 | 229 | -24.3% | FAIL |

### Highest win rates with positive edge (15m)
Strategies passing screening, sorted by win rate, best 8 across all coins.

| Coin / strategy | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| ADA RSI divergence [SL pivot wick] / regime+vol / 2.0R | 132 | 43.9% | 0.20 | 1.24/1.65 | 5/7 | 9.9% | 1.21 | 48 | 6.1% | PASS |
| DOGE Volume surge [SL 2ATR] / sr+stretch / 2.0R | 205 | 42.4% | 0.18 | 1.28/1.32 | 6/6 | 10.6% | 0.92 | 65 | -3.2% | FAIL |
| ADA RSI divergence [SL pivot wick] / trend+accum / 3.0R | 322 | 32.9% | 0.21 | 1.23/1.37 | 5/7 | 20.9% | 0.75 | 104 | -18.5% | FAIL |
| ADA RSI divergence [SL pivot wick] / regime+vol / 3.0R | 130 | 32.3% | 0.18 | 1.23/1.29 | 5/7 | 11.8% | 1.29 | 48 | 9.3% | PASS |
| AVAX EMA 20/50 cross [SL wick] / trend+vol+flow / 3.0R | 464 | 30.8% | 0.17 | 1.24/1.23 | 4/5 | 28.5% | 0.83 | 229 | -24.3% | FAIL |

### Your own strategies (15m)
Shown for every coin, pass or fail. PASS/FAIL in the last column is the holdout (2025 onward).

**EXAMPLE RSI + MACD reversal with trend** (stop: wick, target 2.0R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 19 | 26.3% | -0.35 | 0.64/0.50 | 1/5 | 8.5% | 0.51 | 12 | -3.6% | FAIL |
| LTC | 3 | 0.0% | -0.99 | 0.00/0.00 | 0/3 | 3.2% | 1.61 | 2 | 0.6% | FAIL |
| ETH | 10 | 80.0% | 1.20 | 4.40/inf | 4/5 | 2.0% | inf | 1 | 1.7% | FAIL |
| XRP | 3 | 33.3% | -0.07 | 0.88/0.00 | 1/2 | 2.0% | 0.00 | 1 | -1.0% | FAIL |
| SOL | 1 | 0.0% | -1.00 | 0.00/0.00 | 0/1 | 1.3% | inf | 1 | 1.8% | FAIL |
| BTC | 6 | 33.3% | -0.12 | 1.08/0.00 | 1/3 | 3.1% | 0.00 | 1 | -1.0% | FAIL |
| AVAX | 2 | 0.0% | -1.00 | 0.00/0.00 | 0/2 | 2.0% | 0.00 | 1 | -1.0% | FAIL |
| ADA | 4 | 50.0% | 0.38 | 1.82/1.69 | 2/3 | 1.6% | 4.99 | 4 | 4.2% | FAIL |
| LINK | 3 | 33.3% | -0.10 | 0.84/0.00 | 1/2 | 1.9% | 0.00 | 1 | -1.0% | FAIL |
| BNB | 11 | 36.4% | 0.02 | 1.36/0.55 | 2/5 | 3.6% | 0.50 | 2 | -0.5% | FAIL |
| DOGE | 2 | 100.0% | 1.95 | inf/0.00 | 2/2 | 1.1% | 0.00 | 1 | -1.0% | FAIL |

Screening passed on 0 of 11 coins.

**EXAMPLE Bollinger bounce with volume** (stop: 1.5 ATR, target 1.5R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 7033 | 39.6% | -0.14 | 0.87/0.65 | 0/7 | 100.0% | 0.64 | 1642 | -99.3% | FAIL |
| LTC | 7867 | 39.4% | -0.12 | 0.83/0.79 | 1/8 | 100.0% | 0.77 | 2042 | -96.1% | FAIL |
| ETH | 8772 | 38.9% | -0.15 | 0.82/0.57 | 0/8 | 100.0% | 0.69 | 2249 | -99.2% | FAIL |
| XRP | 7768 | 40.0% | -0.11 | 0.82/0.76 | 0/7 | 100.0% | 0.72 | 2339 | -99.6% | FAIL |
| SOL | 5426 | 38.5% | -0.12 | 0.88/0.74 | 0/5 | 99.9% | 0.70 | 2287 | -98.3% | FAIL |
| BTC | 8868 | 38.5% | -0.18 | 0.79/0.58 | 0/8 | 100.0% | 0.59 | 2228 | -99.8% | FAIL |
| AVAX | 4949 | 39.4% | -0.10 | 0.89/0.82 | 1/5 | 99.6% | 0.70 | 2115 | -96.8% | FAIL |
| ADA | 8126 | 39.3% | -0.11 | 0.84/0.80 | 0/7 | 100.0% | 0.77 | 2225 | -97.9% | FAIL |
| LINK | 7109 | 38.3% | -0.13 | 0.80/0.66 | 0/6 | 100.0% | 0.74 | 2058 | -96.0% | FAIL |
| BNB | 8168 | 38.8% | -0.14 | 0.85/0.66 | 1/8 | 100.0% | 0.63 | 2153 | -99.3% | FAIL |
| DOGE | 6073 | 40.6% | -0.09 | 0.86/0.80 | 0/6 | 99.7% | 0.74 | 2123 | -98.7% | FAIL |

Screening passed on 0 of 11 coins.

**EXAMPLE EMA 9/21 cross** (stop: 2.0 ATR, target 2.0R)

| Coin | Trades | Win | Avg R | PF train/val | Years + | Max DD | Holdout PF | Holdout trades | Holdout return | Holdout |
|---|---|---|---|---|---|---|---|---|---|---|
| TRX | 4599 | 33.3% | -0.12 | 0.88/0.69 | 0/7 | 99.8% | 0.78 | 1373 | -92.6% | FAIL |
| LTC | 5100 | 32.9% | -0.10 | 0.86/0.82 | 0/8 | 99.6% | 0.78 | 1440 | -93.5% | FAIL |
| ETH | 5060 | 33.2% | -0.11 | 0.87/0.79 | 1/8 | 99.8% | 0.85 | 1302 | -75.4% | FAIL |
| XRP | 4544 | 33.4% | -0.09 | 0.84/0.81 | 0/7 | 99.1% | 0.86 | 1260 | -75.3% | FAIL |
| SOL | 3196 | 33.7% | -0.06 | 0.94/0.89 | 0/5 | 91.7% | 0.83 | 1441 | -85.5% | FAIL |
| BTC | 4864 | 31.8% | -0.16 | 0.78/0.64 | 0/8 | 100.0% | 0.72 | 1369 | -94.3% | FAIL |
| AVAX | 3148 | 33.2% | -0.08 | 0.87/0.85 | 0/5 | 93.4% | 0.91 | 1449 | -64.1% | FAIL |
| ADA | 4803 | 33.4% | -0.08 | 0.85/0.86 | 0/7 | 98.8% | 0.83 | 1367 | -76.0% | FAIL |
| LINK | 4393 | 32.3% | -0.11 | 0.87/0.80 | 0/6 | 99.5% | 0.82 | 1308 | -80.8% | FAIL |
| BNB | 4922 | 33.2% | -0.10 | 0.83/0.73 | 1/8 | 99.6% | 0.72 | 1393 | -91.9% | FAIL |
| DOGE | 3813 | 31.6% | -0.14 | 0.67/0.85 | 0/6 | 99.6% | 0.80 | 1341 | -86.9% | FAIL |

Screening passed on 0 of 11 coins.

