# Seller Profit Studio (Android)

Native Android app for Li Pi Studio. It ports the seller profit math from the web calculator in `en/calculator/` to Kotlin, Jetpack Compose, and Material 3.

Use it to price one product, compare Etsy, Amazon FBA, Shopify, and TikTok Shop side by side, and save scenarios on the device.

This folder is also the Android half of a dual iOS + Android starter kit for Li Pi Studio. The app is a calculator only: no checkout, no wallets, and no payment-processor branding.

## What the app does

- Platform selector with the same US fee starting points as the web calculator
- Inputs for sale price, COGS, shipping, ad spend or target ROAS, returns %, and editable platform fees
- One-tap samples, including the signature **$24 Soy Candle**
- Real-time net profit, profit margin, break-even ROAS, ROI, max CPA, and a fee-breakdown bar
- Side-by-side platform comparison
- Saved scenarios stored locally with DataStore
- Offline: no account, no analytics, no network permission

## Profit math

The engine in `ProfitCalculator` follows `en/calculator/index.html`:

```
revenue per unit     = (item price × units + shipping charged) ÷ units
landed cost per unit = product + inbound + packaging + labor + other + shipping cost ÷ units
labor                = minutes ÷ 60 × hourly wage
referral fee         = (item price × units + shipping base) × referral %
processing           = (item price × units + shipping base + taxable amount) × processing % + fixed fee
listing fee          = listing fee × units
net profit           = revenue − landed cost − fees − ads − returns reserve
margin               = net profit ÷ revenue
break-even ROAS      = revenue ÷ profit before ads
```

Default soy candle on Etsy (returns 0, ads 0):

| Field | Value |
|---|---|
| Sale price | $24.00 |
| Product cost | $4.80 |
| Packaging | $0.85 |
| Labor | 25 min × $18/h = $7.50 |
| Shipping label | $5.40 |
| Other cost | $0.30 |
| Etsy fees | 6.5% + 3% + $0.25 + $0.20 = $2.73 |
| Landed cost | $18.85 |
| Net profit | **$2.42** |
| Margin | **10.1%** |

Platform presets (US starting points, all editable):

| Platform | Referral | Processing | Fixed / order | Listing / unit |
|---|---|---|---|---|
| Etsy | 6.5% | 3% | $0.25 | $0.20 |
| Amazon FBA | 15% | — | — | — |
| Shopify | — | 2.9% | $0.30 | — |
| TikTok Shop | 6% | included in referral | — | — |

Android planning extras, both off by default so the soy candle still matches the web page:

- **Returns %** subtracts `returns % × revenue` as expected lost sales.
- **Target ROAS** sets ad spend to `revenue ÷ ROAS`.

Fee presets are estimates for planning. They are not tax, accounting, or legal advice.

## Project layout

```
android/SellerProfitStudio/
  app/src/main/java/com/lipistudio/sellerprofitstudio/
    data/            calculator, presets, DataStore
    viewmodel/       MVVM state
    ui/              Compose screens
  app/src/test/      JUnit profit-math tests
  play-store/        listing copy, 512 icon, privacy note
```

- `minSdk` 26, `targetSdk` 35, `compileSdk` 35
- Application id: `com.lipistudio.sellerprofitstudio`
- Gradle Kotlin DSL, Compose BOM, Material 3

## Prerequisites

- JDK 17 or 21
- Android SDK with platform 35 and build-tools 35
- `local.properties` with `sdk.dir=...` (Android Studio writes this)

## Run unit tests

```bash
cd android/SellerProfitStudio
./gradlew test
```

## Debug APK (sideload on a phone)

```bash
cd android/SellerProfitStudio
./gradlew assembleDebug
```

Artifact:

`app/build/outputs/apk/debug/app-debug.apk`

Install:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On the phone, allow installs from the file manager or `adb`. The debug build uses application id `com.lipistudio.sellerprofitstudio.debug`.

## Release App Bundle (Google Play)

1. Create an upload keystore (keep it offline; never commit it):

```bash
keytool -genkeypair -v \
  -keystore upload-keystore.jks \
  -alias sellerprofit \
  -keyalg RSA -keysize 2048 -validity 10000
```

2. Copy the template and fill in your secrets:

```bash
cp keystore.properties.example keystore.properties
```

```
storeFile=upload-keystore.jks
storePassword=********
keyAlias=sellerprofit
keyPassword=********
```

3. Build the Play bundle:

```bash
./gradlew bundleRelease
```

Artifact:

`app/build/outputs/bundle/release/app-release.aab`

If `keystore.properties` is missing, `bundleRelease` still builds and signs with the debug key so you can inspect the artifact. **Do not upload a debug-signed bundle to Play.** Use your upload key.

4. In Play Console: create the app, complete the store listing from `play-store/listing.md`, upload the `.aab`, and host the privacy policy from `play-store/privacy-policy.md`.

## Play Store readiness

- Adaptive launcher icon (`mipmap-anydpi-v26`) plus legacy mipmaps
- 512×512 store icon: `play-store/icon-512.png`
- Listing template: `play-store/listing.md`
- Privacy policy note: `play-store/privacy-policy.md`
- No ads SDK, no tracking, no account system
- `targetSdk` 35

## Privacy

All calculations and saved scenarios stay on the device. See `play-store/privacy-policy.md` before publishing.
