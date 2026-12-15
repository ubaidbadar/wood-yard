# Wood Yard

Clean Kotlin / Jetpack Compose foundation for building a new app with the existing Lakri design system.

## Retained foundation

- The December 14 design system: all 41 vector icons, launcher artwork, bundled Inter, exact color and typography tokens, spacing, shapes, dimensions and shadows.
- Existing reusable UI components and bottom navigation; no change to their visual implementation.
- Shared display formatters for money, weight, date and time, and their regression tests.
- Android application shell, Gradle configuration, manifest, release tooling and Kotlin Android excellence skill.

There are no product screens, feature routes, dialogs, modal sheets, business state, authentication, APIs or persistence. The app opens one temporary, non-product design-system gallery so the shared components can be inspected. Its controls do not execute workflows.

## Source layout

- `MainActivity.kt`: minimal application shell and preview navigation.
- `ui/theme`: visual tokens, Inter typography and Compose theme.
- `ui/icons`: typed vector icon registry.
- `ui/components/YardComponents.kt`: existing reusable components and bottom navigation.
- `ui/preview/DesignSystemPreview.kt`: temporary neutral component and icon gallery; not a product screen.
- `domain/formatting/YardFormatters.kt`: shared display formatting only.
- `app/src/test`: design-system and formatter regression tests.
- `docs/design-system.md`: design system contract.
- `.agent/skills/kotlin-android-excellence/SKILL.md`: engineering standards.

Build locally when required with `./gradlew :app:assembleDebug`. Existing CI/CD workflows are preserved. This cleanup deliberately skips CI/CD and does not publish to Play.

Add new features only from the new app's requirements. Reuse the existing foundation; do not restore previous screens, speculative modals or legacy product logic.
