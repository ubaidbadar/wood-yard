# Wood Yard

Kotlin and Jetpack Compose Android UI foundation for the Wood Yard app.

## Current state

The repository is intentionally reduced to a UI foundation preview.

- The Home screen is a component showcase for the retained design system.
- All 41 supplied vector icons are displayed on the Home screen.
- Shared cards, action tiles, entry option cards, settings rows, empty states and icon buttons remain available.
- The existing bottom navigation remains visible at the bottom of the Home screen.
- Feature screens and feature-specific/domain implementation have been removed.
- The preview is visual only. Navigation and component actions do not create or save business records.

No backend, database, authentication, transaction persistence, invoice delivery or live business workflow is connected.

## Preserved foundation

- Single-module Android project (`:app`) using Kotlin and Jetpack Compose.
- Application ID and namespace: `pk.woodyard`.
- Existing Gradle wrapper, version catalog, Android manifest and platform resources.
- Centralized Lakri design tokens, light theme, shapes, dimensions and Inter typography.
- Shared UI components and bottom navigation in `YardComponents.kt`.
- Typed icon registry and 41 native Android VectorDrawable assets.
- Bundled Inter 4.1 variable font and SIL Open Font License.
- Kotlin Android excellence skill and repository instructions under `.agent/skills` and `AGENTS.md`.
- Design-system tests and the existing GitHub Actions workflow definitions.

## Project layout

- `MainActivity.kt`: minimal app shell, Home preview and bottom navigation.
- `ui/theme`: centralized design tokens, typography and Material 3 theme.
- `ui/icons`: typed vector icon registry and Compose wrapper.
- `ui/components/YardComponents.kt`: shared cards, badges, icon buttons, action tiles, settings rows, empty states and bottom navigation.
- `ui/home/HomeScreen.kt`: visual showcase of the retained UI foundation.
- `app/src/main/res/drawable`: supplied native vector icons and launcher artwork.
- `.agent/skills/kotlin-android-excellence`: Android engineering guidance.

Reserved feature package folders are kept as empty scaffolding for future implementation.

## Build and verify

Use the existing Gradle tasks when you are ready to build:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

CI/CD workflow files were preserved and were not run as part of this UI cleanup.

## Product boundaries

Do not add business screens, backend calls, authentication, database persistence, sample transactions or local-only success states unless explicitly requested. Do not copy Qist credentials, APIs, authentication or device-locker behavior into Wood Yard.
