# Wood Yard (Bura) project instructions

Read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` before Android planning, implementation, review or QA. Follow its requirements and inspect affected code before changing it.

## Current repository state

- Single-module Kotlin / Jetpack Compose Android app in `:app`. Package `pk.woodyard`.
- The product is **Bura**, a sawdust (bura) business app: buy from arris, have laborers collect, keep stock in warehouses, deliver to receivers, pay laborers and track money. Product rules are in `docs/product-spec.md`.
- Sign-in, accounts and all business data use Firebase Auth and Firestore, offline-first. Setup is in `docs/firebase-setup.md`; security rules are in `firebase/firestore.rules`.
- The UI is in English and Urdu (right-to-left). All user-visible text comes from `strings.xml` and `values-ur/strings.xml`.
- Bottom navigation is Home, Stock, People, More with a raised Add action. Pages reached from More keep the bar.

## Project structure

- `MainActivity.kt`: applies the saved language and hosts `WoodYardRoot`.
- `app/`: `AppContainer` (manual dependency injection, per-user `Session`), `AppPreferences` (language), `WoodYardApplication`.
- `domain/`: pure Kotlin with no Android or Firebase imports. `model` (money, weight, entries, people), `calc` (stock and cost, balances, reports, statements, invoicing), `rules` (input parsing, stock guard), `export` (CSV).
- `core/`: shared infrastructure. `form` (FormController, validators), `action` (ActionExecutor), `query` (QueryState, summaries), `feedback` (one-time messages), `viewmodel`, `pdf`, `share`, `image`, `text`, `error`, `time`.
- `data/`: repository interfaces in `Contracts.kt`; `firebase/` holds the Firestore and Auth implementations. Nothing outside `data/firebase` and `app/` imports Firebase.
- `ui/theme`, `ui/icons`, `ui/components`: the Lakri design system (see below).
- `ui/common`: shared screen pieces: `YardScreen`, `QueryContent`, pickers, money and weight fields, slip section, formats, activity and person rows.
- `ui/nav`: `Routes` and `AppNavigator`; screens call named actions and never build route strings.
- `ui/shell`: root, navigation host, splash, language dialog and the not-configured screen.
- `ui/<feature>`: `auth`, `setup`, `home`, `stock`, `people`, `entry`, `activity`, `invoice`, `statement`, `reports`, `dues`, `settings`, `verify`, `more`.
- `docs/`: `design-system.md`, `product-spec.md`, `firebase-setup.md`, `PLAY_STORE_RELEASE.md`.
- `app/src/test`: pure JVM tests for the domain and the design system.

Preserve the Gradle setup, release workflows, icons, design system and skills unless a task explicitly requires changing them. Do not dispatch CI/CD workflows unless requested.

## Mandatory visual system

The supplied `DS_Type.dc.html` and `DS_Controls.dc.html` are the source of truth for type, spacing, shape, component dimensions, button/input states and shadows. Do not approximate their values with default Material 3 styling.

- Use the bundled Inter family and `YardTypography`; no additional font families.
- The web reference exposes the Inter weight axis. The bundled TTF also contains optical sizing, so keep it fixed at optical-size axis value 14 to avoid optical-size changes that are absent from the reference.
- Use `YardColors`, `YardSpacing`, `YardDimensions`, `YardRadii`, `YardShapes` and `YardShadows`; do not hard-code colors or routine dimensions in screens.
- Use `Modifier.dropShadow` with the shared `YardShadows` values for cards, the raised action and selected segmented items; do not replace these with default Material elevation.
- Use `YardPrimaryButton` and `YardSecondaryButton` for actions. Preserve the reference primary default/pressed/disabled colors and secondary border/shape/typography.
- Use `YardTextField`, `YardLargeNumberField` and `YardTableCellField` for labeled inputs. Preserve the 56/80/48dp heights, inline labels, focus/error/disabled visuals, keyboard options and trailing-content slot.
- Use `YardSwitch` for the 52×32dp switch, `YardChip` for 44dp selection chips, `YardSegmentedControl` for segmented choices, `YardIconButton` for 44dp circular icon controls and `YardFloatingActionButton` for the 56dp raised action.
- Do not copy CSS/HTML into production screens; port the design values into shared Kotlin tokens and Compose components.
- Preserve tabular figures for numeric values.
- The reference defines a light palette only. Do not add dynamic colors or invent a dark theme.
- Use `WoodYardIcon` and the 41 supplied VectorDrawable resources; do not use emoji, PNG icon replacements or a second icon library.
- Keep standalone icon accessibility labels; pass null only for decorative icons or icons duplicated by adjacent text.

## Product boundaries

- Do not copy Qist authentication, device-locker behavior, backend URLs, Firebase configuration, credentials or product logic into this app.
- Never commit Firebase keys, `google-services.json`, service accounts or keystores. Firebase options come from `FIREBASE_API_KEY`, `FIREBASE_APP_ID` and `FIREBASE_PROJECT_ID` at build time.
- Do not add fake APIs, sample records or local-only success states. A save is shown as done only after Firestore accepted it locally, and as "waiting to sync" when the server has not confirmed.
- Ledger entries are immutable. Fix a mistake by voiding the entry and recording a new one; never edit or delete a posted entry.
- Money is `Long` paisa and weight is `Long` kg. Never use `Float` or `Double` for either. Profit uses the cost of bura **sold**, not purchases.
- Every munn lives in one warehouse, every move should carry a slip or photo, and a purchase reduces the arri's advance (the three rules of the Plan screen).
- New strings go into both language files in the same change. Figures always use Western digits.

## Engineering expectations

- Follow the complete Kotlin Android excellence skill.
- Reuse the design system and existing components before creating new variants.
- Keep mutable state ownership clear and business rules in pure Kotlin where practical.
- Avoid deprecated APIs, speculative dependencies and unnecessary abstractions.
- Verify build, unit tests, lint and relevant device behavior when requested; report checks accurately. If the toolchain is unavailable, say the code was not built (SKILL.md section 26).
- Never commit signing keys, service-account JSON, credentials or secrets.
