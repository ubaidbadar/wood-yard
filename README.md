# Wood Yard

Kotlin and Jetpack Compose Android app foundation for the Wood Yard business-management system.

## Current implementation

The app now contains the nine supplied screen designs, built on the Lakri design system:

1. Home dashboard
2. Add new entry bottom sheet
3. New sale
4. Calculate wood (Sawn, Round log, Weight and Pieces modes)
5. Sale saved / receipt
6. Wood in / supplier purchase
7. Stock overview
8. Categories and rates
9. Edit category

The main navigation connects Home, Stock, New sale, Wood in, Calculate wood, Categories and Edit category. The Sale saved screen is ready to receive a confirmed receipt from a future persistence flow; it is not shown as a fake local save.

**Backend and persistence are not connected yet.** Runtime screens therefore use honest empty/loading-ready states instead of fabricated business records. Sample values are confined to Compose previews. Save, upload, share and print actions are disabled or clearly report that the integration is not connected; no local-only action claims to have persisted a sale or purchase.

## Responsive behavior

- All layout dimensions use Android `dp`; typography uses `sp`. No device-specific pixel scaling or fixed 390px canvas.
- The reference is 390dp wide. Page content uses 12dp horizontal inset below 360dp, 16dp otherwise, and a centered 840dp maximum width on larger screens.
- Two-column form rows stack when the available width is too small. The calculator switches from four compact fields to two rows on narrow phones. Stock and dashboard grids adapt to available width.
- Input, header and bottom-navigation heights grow with the user's system font scale. Scroll content and sticky actions remain separate so forms do not cover the action area or keyboard.
- Every supplied screen has previews for a 320dp phone, a 360dp phone with 1.3x font scale, and the 390dp reference size.

## Preserved foundation

- Single-module Android project (`:app`) using Kotlin and Jetpack Compose.
- Application ID and namespace: `pk.woodyard`.
- Existing Gradle wrapper, version catalog, Android manifest and platform resources.
- Original package layout, repository instructions and Kotlin Android excellence skill.
- Existing CI/CD workflow files are not part of this screen implementation.

## Design system

The supplied Lakri design-system HTML is the source of truth. See [docs/design-system.md](docs/design-system.md).

- Bundled Inter 4.1 variable font (offline), with SIL OFL license in `app/src/main/assets/fonts/Inter-OFL.txt`.
- Exact light color palette, type scale, tabular numerals, spacing, corner radii, component dimensions and shadows.
- Centralized Compose Material 3 theme and design tokens.
- Reusable buttons, controlled inputs, search, adaptive field pairs, chips, segmented controls, avatar selectors, cards, list rows, amount rows, status tags, progress, notices, empty states, headers, bottom navigation and sticky action bars.
- Vector-style wood-grain artwork and 41 native Android VectorDrawable icons with a typed Compose registry.
- Shared money, quantity, cubic-feet, wood-weight, date and time formatting.

## Project layout

- `MainActivity.kt` and `WoodYardApp.kt`: Android entry point and screen navigation.
- `ui/home`, `ui/entry`, `ui/sale`, `ui/calculator`, `ui/woodin`, `ui/stock`, `ui/categories`: supplied screen implementations.
- `ui/components`: canonical shared Compose component library and responsive layout primitives.
- `ui/model`: typed screen UI-state models.
- `ui/theme`: centralized design tokens, Inter typography and app theme.
- `ui/icons`: typed vector icon registry and Compose wrapper.
- `domain/calculations`: pure sawn, round-log, weight and pieces calculations.
- `domain/formatting`: shared display formatters.
- `app/src/test`: unit tests for calculations, formatting and design-system tokens.

## Build and verify

~~~bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
~~~

The existing GitHub Actions workflows remain available for repository validation and Play internal testing.

## Product boundaries

No backend, authentication, database, persistence, synchronization, QR verification, WhatsApp delivery, photo upload or printing integration is connected yet. Do not represent preview or local-only behavior as a saved business record. Do not copy Qist credentials, APIs, authentication or device-locker behavior into Wood Yard.
