# Wood Yard

An Android UI prototype for a wood-yard sales and stock workflow, built with Kotlin and Jetpack Compose.

## Included screens

- Home dashboard with cash summary, quick actions, receivables/payables, recent activity and bottom navigation.
- Add-entry bottom sheet.
- New sale screen with customer, wood types, quantity/rate summary and paid-now field.
- Sawn wood calculator with multiple size rows and live CFT calculation.
- Sale confirmation screen with bill totals, balance breakdown and print/share actions.

## Shared design system

The app uses a small shared design system under `app/src/main/kotlin/pk/woodyard/ui`:

- `theme/WoodYardTheme.kt`: palette, typography, shapes and spacing tokens.
- `components/WoodYardComponents.kt`: cards, buttons, fields, icon tiles, page header and bottom navigation.
- Feature screens compose these shared primitives rather than restyling every screen independently.

## Run

Open the project in Android Studio or run:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

The current screens use sample data to reproduce the supplied references. No backend, database, real sale persistence, WhatsApp integration or print service is connected yet. The save action navigates to the confirmation preview only.
