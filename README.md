# Wood Yard

Kotlin and Jetpack Compose Android foundation for the Wood Yard business-management app.

## Current state

The repository has been reset to a clean scaffold. Previous feature screens, prototype data, business calculations and feature-specific tests were removed so the product can be rebuilt deliberately. The app currently launches a themed empty Compose surface; purchasing, stock, sales and accounting workflows are not implemented.

## Preserved foundation

- Single-module Android project (`:app`) using Kotlin and Jetpack Compose.
- Application ID and namespace: `pk.woodyard`.
- Existing Gradle wrapper, version catalog, Android manifest and platform resources.
- Original package layout for domain, shared UI, theme, forms, models and feature areas.
- Kotlin Android excellence skill and repository instructions under `.agent/skills` and `AGENTS.md`.
- GitHub Actions CI and Google Play internal-testing release workflows.

## Design system

The supplied Lakri design-system HTML is the source of truth. See [docs/design-system.md](docs/design-system.md).

- Bundled Inter 4.1 variable font (offline), with the SIL OFL license bundled in `app/src/main/assets/fonts/Inter-OFL.txt`.
- Exact light color palette, type scale, tabular numerals, spacing, corner radii, component dimensions and shadows.
- Centralized Compose Material 3 theme and design tokens.
- Reusable Compose buttons, controlled fields, chips, segmented controls, avatar selectors, cards, list rows, status tags, progress, notices, empty states, headers, bottom navigation and sticky action bars.
- A 390dp Compose Preview gallery for visual inspection of the shared components.
- Shared money, wood-weight, date and time formatting.
- 41 native Android VectorDrawable icons with a typed Compose registry.

## Project layout

- `app/src/main/kotlin/pk/woodyard`: Android entry point and product packages.
- `ui/theme`: centralized design tokens, Inter typography and app theme.
- `ui/icons`: typed vector icon registry and Compose wrapper.
- `domain/formatting`: shared display formatters.
- `ui/home`, `ui/entry`, `ui/sale`, `ui/calculator`, `ui/woodin`, `ui/stock`, `ui/categories`: reserved feature packages.
- `ui/components`: canonical shared Compose component library.
- `ui/forms`, `ui/model`: reserved shared infrastructure packages.
- `app/src/test`: unit tests for shared design tokens and formatting rules.

## Build and verify

```bash
./gradlew :app:assembleDebug :app:bundleRelease :app:test :app:lintDebug :app:lintRelease
```

The GitHub Actions CI workflow runs build, lint and unit-test checks. The main-branch Play Store workflow is preserved; merging app changes to `main` can trigger an internal-testing release when the required signing and Play Console secrets are configured.

## Product boundaries

No backend, authentication, database, persistence, synchronization, QR verification, WhatsApp delivery, printing or live business workflow is implemented in this scaffold. Do not represent preview or local-only behavior as a saved business record. Do not copy Qist credentials, APIs, authentication or device-locker behavior into Wood Yard.
