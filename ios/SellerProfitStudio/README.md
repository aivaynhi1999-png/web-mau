# Seller Profit Studio for iOS

Native SwiftUI starter kit from **Li Pi Studio**. It ports the free seller profit calculator at [`en/calculator/`](../../en/calculator/) to iOS 17+, with the same fee presets and the signature **$24 soy candle** sample.

This folder is a self-contained Xcode project. It has no third-party packages.

## What it calculates

Net profit per unit follows the web calculator:

1. Revenue per unit = `(item price × units + shipping charged to the buyer) ÷ units`
2. Landed cost per unit = product cost + inbound + packaging + labor (`minutes ÷ 60 × wage`) + other cost + shipping/fulfillment ÷ units
3. Marketplace / referral fee, payment processing, listing fee, and optional extra percentage fees
4. Profit before ads = revenue − landed cost − fees
5. Net profit = profit before ads − ad spend

When **Returns %** is `0` (the soy candle default), results match the web page exactly.

Optional iOS extras:

- **Target ROAS** converts to ad spend as `revenue ÷ ROAS`
- **Returns %** estimates expected profit: a returned unit loses revenue; percentage fees are treated as refunded; listing fees and ads stay spent; product cost is recovered on restock; packaging, labor, shipping, inbound, and other costs are not

Break-even ROAS = `revenue ÷ profit before ads`. If it is `3.00x`, every `$1` of ads must bring `$3` of revenue just to break even.

## Platform fee presets

| Platform | Referral | Processing | Fixed / order | Listing |
|---|---|---|---|---|
| Etsy (US) | 6.5% | 3% | $0.25 | $0.20 |
| Amazon FBA (US) | 15% | 0% | $0 | $0 |
| Shopify (US, Basic) | 0% | 2.9% | $0.30 | $0 |
| TikTok Shop (US) | 6% | 0% | $0 | $0 |

Percentage fees apply to shipping charged to the buyer by default. Every fee field is editable.

## $24 soy candle defaults

| Field | Value |
|---|---|
| Sale price | $24.00 |
| COGS | $4.80 |
| Packaging | $0.85 |
| Labor | 25 min at $18/hr ($7.50) |
| Shipping / fulfillment | $5.40 |
| Other cost | $0.30 |
| Landed cost | $18.85 |
| Ads / returns | $0 / 0% |

Expected Etsy result: fees **$2.73**, net profit **$2.42**, margin **10.1%**, break-even ROAS **9.92x**.

## Open, build, test

```bash
cd ios/SellerProfitStudio
open SellerProfitStudio.xcodeproj
```

Regenerate the Xcode project after editing `project.yml`:

```bash
xcodegen generate
```

Command-line build and tests (pick an installed simulator):

```bash
xcodebuild -project SellerProfitStudio.xcodeproj \
  -scheme SellerProfitStudio \
  -destination 'platform=iOS Simulator,name=iPhone 18 Pro' \
  -derivedDataPath DerivedData \
  build test
```

## App structure

- `Engine/ProfitEngine.swift` — pure calculation, unit-tested
- `Models/` — platforms, inputs, sample presets, saved scenarios
- `Views/` — calculator, side-by-side platform comparison, saved scenarios
- Light and dark appearance follow the system, or can be set in the calculator toolbar

Saved scenarios are stored as JSON in Application Support on device. Nothing is uploaded.

Planning tool only — not tax, accounting, or legal advice. Fee presets are public US starting points and can change by category, plan, or country.

© Li Pi Studio
