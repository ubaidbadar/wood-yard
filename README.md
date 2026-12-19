# Wood Yard

A clean Kotlin / Jetpack Compose foundation for building a brand-new app with the supplied Lakri design system.

## Current state

The app intentionally opens a design-system gallery, not a product screen. The gallery previews the reusable controls and 41 vector icons. The bottom navigation is pinned to the bottom and only changes its selected visual state. No business records, backend, authentication, modal workflows or persistence are connected.

## Preserved foundation

- Original Lakri color palette, Inter typography, spacing, dimensions, radii and shadow specifications.
- All 41 native VectorDrawable icons and launcher artwork.
- Existing reusable cards, metric cards, action tiles, entry option cards, settings rows, empty states and bottom navigation.
- Reusable primary/secondary buttons with pressed/disabled states; labeled fields with focus/error/disabled states; large-number and table-cell fields; chips, segmented controls, switches, icon buttons, floating action buttons, status tags, warning notices, avatars, page headers and bottom action bar.
- Shared money, weight, date and time display formatters with regression tests.
- Bundled Inter variable font and its license.
- Gradle configuration, Android manifest, Kotlin Android excellence skill, project instructions and CI/CD definitions.

## Source layout

- `MainActivity.kt`: minimal app shell, gallery and bottom navigation.
- `ui/theme`: canonical colors, typography, dimensions, spacing, shapes and shadow tokens.
- `ui/icons`: typed registry for the supplied vector icons.
- `ui/components/YardComponents.kt`: cards, icon controls, standalone floating action button, reusable tiles, settings/empty states and bottom navigation.
- `ui/components/YardFormComponents.kt`: buttons, fields, chips, segmented control, tags, notices, avatars, page header and sticky action footer.
- `ui/preview/DesignSystemPreview.kt`: temporary component gallery only.
- `domain/formatting/YardFormatters.kt`: shared display formatting only.
- `docs/design-system.md`: reference contract.
- `.agent/skills/kotlin-android-excellence/SKILL.md`: engineering standards.

## Design rules

- Use the shared tokens and components; do not hard-code colors, radii, routine spacing or type styles in new screens.
- Reuse existing components before adding variants.
- Apply card, raised-action and selected-segment shadows through `Modifier.dropShadow` using the exact `YardShadows` radius, offset and color tokens.
- Do not restore old product screens, feature routes, modal sheets or business logic.
- Keep the UI state in the component/screen that owns it; do not introduce fake persistence.
- Use the supplied Inter family. The bundled TTF has an extra optical-size axis fixed at optical-size axis value 14 to match the reference web font's default optical sizing.
- Cards, raised actions and selected segmented items use `Modifier.dropShadow` with the reference blur radii, offsets and colors. Browser and Android rasterizers may still differ slightly at blur edges.

## Local verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

CI/CD was not run as part of the design-system correction.

## Open source

Wood Yard is open source under the [MIT License](LICENSE). Anyone can fork this repository and open pull requests — see [CONTRIBUTING.md](CONTRIBUTING.md) to get started.
