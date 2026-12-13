# Wood Yard

An Android UI prototype for a wood-yard sales, purchasing and stock workflow, built with Kotlin and Jetpack Compose.

## Included screens

- Home dashboard with cash summary, quick actions, receivables/payables, recent activity and bottom navigation.
- Add-entry bottom sheet.
- New sale screen with customer, wood types, quantity/rate summary and paid-now field.
- Sawn wood calculator with multiple size rows and live CFT calculation.
- Sale confirmation preview with bill totals and balance breakdown.
- Wood purchase: Munn, kg, mixed Munn + kg, decimal Munn, per-Munn/per-kg rates, optional round-log measurement, supplier advance, transport/loading and settlement.
- Stock: buying-rate valuation, category quantities, low-stock indication, cutting and adjustment entry points.
- Cutting batch: raw-weight input, separate CFT/by-product outputs, labour/machine costs and cost-allocation choice.
- Sales and activity: sample invoice/transaction history and invoice preview with an explicitly non-live verification state.
- Khata: customer, supplier and labour directory with party-ledger preview.
- Labour: worker balances, wage methods and payment receipt workflow.
- Expenses: operating versus production cost entry.
- Accounts and reports: cash/bank overview, daily cashbook and profitability/stock report previews.
- More: grouped navigation to the business modules.
- Categories and rates: searchable category list with buying, wholesale and selling rates.
- Edit category: wood artwork, unit, low-stock threshold, buying/selling/wholesale/minimum rates and rate-history entry point.

## Shared design system

The shared design system lives under `app/src/main/kotlin/pk/woodyard/ui`:

- `theme/WoodYardTheme.kt`: palette, typography, shapes, spacing and sizing tokens.
- `components/WoodYardComponents.kt` and `components/YardLayout.kt`: cards, buttons, fields, unit selector, status pill, info banner, amount row, sticky footer, bottom navigation and shared modal bottom sheet.
- `components/YardWoodArtwork.kt`: one shared wood-grain/sawdust renderer used by sale, stock, category and wood-in screens.
- `forms/YardFormState.kt`: typed form values, field errors, validation, saved-state support and duplicate-submit protection.
- `model`: shared category/unit models and the reference-only sample data used by the prototype.
- `domain`: pure timber-volume, weight-purchase, wood-in settlement and stock-valuation calculations.

Feature screens compose these shared primitives instead of restyling repeated controls independently.

## Run and verify

Open the project in Android Studio or run:

```bash
./gradlew :app:assembleDebug :app:bundleRelease :app:test :app:lintDebug :app:lintRelease
```

## Product plan

See [docs/product-plan.md](docs/product-plan.md) for the full timber measurement rules, purchase/cutting/sales/labour workflows, accounting invariants, invoice verification model and phased delivery plan.

The default weight conversion is 1 Munn = 40 kg. Purchase entry preserves mixed and decimal quantities and the original rate basis; CFT remains a separate volume measurement.

## Current integration boundary

This is still a UI prototype. Reference figures and category records are sample data; preview actions are not persisted to a database or backend. Purchase, cutting, party-ledger, labour, expense, accounts and report screens demonstrate workflows only. Online invoice verification, QR generation, WhatsApp delivery, printing, file storage, stock posting and financial ledger persistence are not connected. No preview action claims a real transaction was saved or a message was sent.

The Google Play internal-testing workflow runs on pushes to `main`. Configure the upload keystore and Play service-account secrets as documented in [docs/PLAY_STORE_RELEASE.md](docs/PLAY_STORE_RELEASE.md) before expecting automatic publication.
