# Wood Yard (Bura)

Bura is an Android app for a sawdust business. It records buying from arris, collecting by laborers, stock in several warehouses, deliveries to receivers with invoices, payments, expenses, and shows what you are owed, what you owe and your real profit. It works in English and Urdu and keeps working without internet.

Built with Kotlin and Jetpack Compose on the Lakri design system, with Firebase Auth and Firestore.

## Run it

1. Create a Firebase project and put its three keys in the build, see [`docs/firebase-setup.md`](docs/firebase-setup.md). Without them the app shows a "not connected" screen.
2. Deploy [`firebase/firestore.rules`](firebase/firestore.rules).
3. `./gradlew :app:assembleDebug`

## Screens

- **Account:** welcome, sign in, create account, forgot password, first-time business setup, account and delete account.
- **Home:** money summary, quick actions, recent history.
- **Stock:** all warehouses with cost, warehouse detail, add or edit, move stock, stock adjustment.
- **People:** laborers, receivers, arris, profiles with balances, statements, reminders.
- **New entry:** buy, collect, deliver (many trucks, many warehouses), move stock, give advance, pay laborer, receive payment, expense.
- **Records:** history with filters, entry detail with void, slip viewer, invoice with PDF, WhatsApp and text sharing, public invoice verification.
- **Insights:** reports with correct profit, dues, CSV export.
- **Settings:** business profile, data and sync, language, account.

The product rules, including the bugs found in the original design and how they were resolved, are in [`docs/product-spec.md`](docs/product-spec.md).

## Source layout

See `AGENTS.md` for the full map. In short: `domain/` is pure Kotlin business rules, `core/` is shared infrastructure, `data/` holds the repository interfaces and the Firebase implementation, and `ui/` holds the design system and one folder per feature.

## Design rules

- Use the shared tokens and components; do not hard-code colors, radii, routine spacing or type styles in screens.
- Reuse existing components before adding variants; forms use `FormController`, writes use `ActionExecutor`, reads use `QueryContent`.
- Use the supplied Inter family. Cards, raised actions and selected segments use `Modifier.dropShadow` with the shared `YardShadows`.

## Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

The domain rules (stock cost, receipt allocation, profit, statements, invoice codes) are covered by JVM unit tests in `app/src/test`.

## Open source

Wood Yard is open source under the [MIT License](LICENSE). Anyone can fork this repository and open pull requests — see [CONTRIBUTING.md](CONTRIBUTING.md) to get started.
