# CryptoBot AI — Penny Trader (starter)

This is an Android Studio/Gradle project for a **paper-trading prototype**.

## Current behavior
- Starts with a simulated $1 principal.
- Simulates a market price.
- Buys in the simulation, then sells when the simulated price is at least $0.01 above the entry price per coin.
- Tracks simulated realized profit and recycles simulated principal.
- Shows a basic activity log.

## Important limitations
This starter does **not** connect to Kraken, Coinbase, Binance.US, or any other exchange. It does not place real orders, predict real prices, hold API keys, or withdraw funds. The price feed is random simulation data. Fees, spreads, minimum order sizes, partial fills, and network withdrawal costs are not modeled. Do not enter exchange credentials or send funds to this demo.

The one-cent target is a price movement per coin, not a guaranteed one-cent profit per trade. Realized profit must be calculated after fees, spread, and slippage. A $1 order may be below an exchange's minimum order size.

## Build an APK without Android Studio
1. Create a GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Select **Build Android APK** and press **Run workflow**.
4. When the run finishes, open it and download the `CryptoBotAI-debug-apk` artifact.
5. Extract the downloaded ZIP; the APK is `app-debug.apk`.

If GitHub asks to enable Actions, enable them for the repository first.

## Build locally
Install JDK 17 and Android SDK, then run:
`gradle assembleDebug`

The APK output is:
`app/build/outputs/apk/debug/app-debug.apk`

## Before live trading
A production version needs exchange-specific API integrations, read/trade-only API keys, a secure backend or Android Keystore design, order validation, rate-limit handling, fee-aware profitability checks, minimum-size checks, audit logs, withdrawal allowlists and strong confirmation controls. Exchange withdrawal APIs should not be enabled by default.
