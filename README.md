# Wood Yard

Kotlin and Jetpack Compose Android foundation for the Wood Yard business-management app.

## Current state

The app now includes the Home dashboard and More hub, built on the clean Lakri foundation. These are presentation and navigation foundations only: no business API, database, authentication, transaction persistence, invoice delivery or staff-management backend is connected.

- Dashboard values remain unavailable until a real business data source is connected; no demo totals or sample transactions are shown.
- More menu items clearly indicate that their workflows are not connected yet; no settings are falsely reported as saved.
- Stock and Ledger navigation destinations remain disabled until those screens are implemented.
- The central add button opens the planned entry choices, with clear messaging that no record is created yet.

## Preserved foundation

- Single-module Android project (\`:app\`) using Kotlin and Jetpack Compose.
- Application ID and namespace: \`pk.woodyard\`.
- Existing Gradle wrapper, version catalog, Android manifest and platform resources.
- Original package layout for domain, shared UI, theme, forms, models and feature areas.
- Kotlin Android excellence skill and repository instructions under \`.agent/skills\` and \`AGENTS.md\`.
- GitHub Actions CI and Google Play internal-testing release workflows.

## Design system

The supplied Lakri design-system HTML is the source of truth. See [docs/design-system.md](docs/design-system.md).

- Bundled Inter 4.1 variable font (offline), with the SIL OFL license bundled in \`app/src/main/assets/fonts/Inter-OFL.txt\`.
- Exact light color palette, type scale, tabular numerals, spacing, corner radii, component dimensions and shadows.
- Centralized Compose Material 3 theme and design tokens.
- Shared money, wood-weight, date and time formatting.
- 41 native Android VectorDrawable icons with a typed Compose registry.

## Project layout

- \`app/src/main/kotlin/pk/woodyard\`: Android entry point and product packages.
- \`ui/theme\`: centralized design tokens, Inter typography and app theme.
- \`ui/icons\`: typed vector icon registry and Compose wrapper.
- \`ui/components/YardComponents.kt\`: shared cards, action tiles, settings rows, empty states and bottom navigation.
- \`ui/home/HomeScreen.kt\`: Home dashboard.
- \`ui/more/MoreScreen.kt\`: More/settings hub.
- \`domain/formatting/YardFormatters.kt\`: shared display formatters.

## Build and verify

\`\`\`bash
./gradlew :app:assembleDebug :app:bundleRelease :app:test :app:lintDebug :app:lintRelease
\`\`\`

The GitHub Actions CI workflow runs build, lint and unit-test checks. The main-branch Play Store workflow is preserved; merging app changes to \`main\` can trigger an internal-testing release when the required signing and Play Console secrets are configured.

## Product boundaries

No backend, authentication, database, persistence, synchronization, QR verification, WhatsApp delivery, printing or live business workflow is implemented in this scaffold. Do not represent preview or local-only behavior as a saved business record. Do not copy Qist credentials, APIs, authentication or device-locker behavior into Wood Yard.
