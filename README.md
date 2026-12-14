# Wood Yard

A Kotlin and Jetpack Compose Android project foundation for the Wood Yard business-management app.

## Current state

This repository has intentionally been reset to a clean scaffold. Existing feature screens, theme implementation, prototype data, domain calculations and feature tests have been removed so the product can be rebuilt deliberately. The project currently launches an empty Compose surface; it is not a working purchasing, stock, sales or accounting application.

## Preserved foundation

- Single-module Android project (`:app`) using Kotlin and Jetpack Compose.
- Application ID and namespace: `pk.woodyard`.
- Existing Gradle wrapper, version catalog, Android manifest and app resources.
- Original package layout for domain, shared UI, theme, forms, models and feature areas.
- Kotlin Android excellence skill and repository instructions under `.agent/skills` and `AGENTS.md`.
- GitHub Actions CI and Google Play internal-testing release workflows.
- Design-system and Play Store release documentation.

## Vector icon system

The supplied icon sheet is implemented as **41 native Android VectorDrawable XML resources** in `app/src/main/res/drawable`. The Compose registry and `WoodYardIcon` wrapper live in `ui/icons/WoodYardIcons.kt`.

All icons use a 24 × 24 viewport, 1.75 px strokes, rounded line caps and joins, transparent fills, and inherit their displayed color through Compose's content tint. The shared size tokens are 16, 18, 20, 24 and 28 dp. Use the registry rather than adding emoji, raster icons or a second icon library. Standalone icons have an accessibility label by default; pass `contentDescription = null` only when an icon is decorative or its adjacent text already conveys the same meaning.

Included icons: home, layers, book, grid, plus, back, chev, truck, tag, saw, users, wallet, up, down, send, shield, bell, log, alert, phone, user, file, chart, lock, cloud, copy, check, share, search, x, edit, trash, calendar, download, filter, clock, scale, globe, settings, qr, printer.

## Project layout

- `app/src/main/kotlin/pk/woodyard`: minimal Android entry point and product packages.
- `ui/icons`: typed icon registry and Compose icon wrapper.
- `ui/theme`: reserved for the future Compose theme implementation; visual tokens remain documented in `docs/design-system.md`.
- `ui/home`, `ui/entry`, `ui/sale`, `ui/calculator`, `ui/woodin`, `ui/stock`, `ui/categories`: reserved feature packages.
- `ui/components`, `ui/forms`, `ui/model`: reserved shared UI infrastructure packages.
- `domain`: reserved for pure Kotlin business rules.
- `app/src/test`: mirrors the package layout for future tests.

## Build and verify

Open the project in Android Studio or run:

```bash
./gradlew :app:assembleDebug :app:bundleRelease :app:test :app:lintDebug :app:lintRelease
```

The GitHub Actions CI workflow runs build, lint and unit-test checks. The main-branch Play Store workflow is preserved; merging app changes to `main` can trigger an internal-testing release when the required signing and Play Console secrets are configured. Do not treat this scaffold as a production-ready release.

## Product boundaries

No backend, authentication, database, persistence, synchronization, QR verification, WhatsApp delivery, printing or live business workflow is implemented in this scaffold. Do not represent preview or local-only behavior as a saved business record. Do not copy Qist credentials, APIs, authentication or device-locker behavior into Wood Yard.
