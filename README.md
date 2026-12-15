# Wood Yard

A clean Kotlin / Jetpack Compose foundation for building a brand-new app with the supplied Lakri design system.

## Current state

The app intentionally opens a responsive design-system gallery, not a product screen. It previews reusable controls, cards, lists, messages and all 41 vector icons. Compact windows use the bottom navigation; medium and larger windows use the branded navigation rail. No business records, backend, authentication, modal workflows or persistence are connected.

## Preserved foundation

- Original Lakri light palette, proposed dark palette tokens (not activated), Inter typography, spacing, component dimensions, radii and shadow specifications.
- Standard Android window-size breakpoints, centralized responsive layout tokens and minimum-width card grids.
- Reusable hero/metric cards, list rows, normalized progress bars and warning/success message banners.
- All 41 native VectorDrawable icons and launcher artwork.
- Existing reusable cards, metric cards, action tiles, entry option cards, settings rows, empty states and bottom navigation.
- Reusable primary/secondary buttons with pressed/disabled states; labeled fields with focus/error/disabled states; large-number and table-cell fields; chips, segmented controls, switches, icon buttons, floating action buttons, status tags, warning notices, avatars, page headers and bottom action bar.
- Shared money, weight, date and time display formatters with regression tests.
- Bundled Inter variable font and its license.
- Gradle configuration, Android manifest, Kotlin Android excellence skill, project instructions and CI/CD definitions.

## Source layout

- `MainActivity.kt`: minimal app shell, gallery and bottom navigation.
- `ui/theme`: canonical colors, typography, component dimensions, responsive window-size classes, spacing, shapes and shadow tokens.
- `ui/theme/YardResponsive.kt`: app-window classification, responsive layout specification and grid-column math.
- `ui/icons`: typed registry for the supplied vector icons.
- `ui/components/YardComponents.kt`: surface cards, adaptive FlowRow grid, icon controls, standalone floating action button, reusable tiles, settings/empty states, bottom navigation and navigation rail.
- `ui/components/YardDataComponents.kt`: hero/metric cards, list rows, progress bars and message banners.
- `ui/components/YardFormComponents.kt`: buttons, fields, chips, segmented control, tags, notices, avatars, page header and sticky action footer.
- `ui/preview/DesignSystemPreview.kt`: temporary component gallery only.
- `domain/formatting/YardFormatters.kt`: shared display formatting only.
- `docs/design-system.md`: reference contract.
- `.agent/skills/kotlin-android-excellence/SKILL.md`: engineering standards.

## Design rules

- Use the shared tokens and components; do not hard-code colors, radii, routine spacing or type styles in new screens.
- Use `BoxWithConstraints` and `YardResponsiveLayout` for app-window decisions. Never branch on device model, `isTablet` or raw pixel resolution.
- Keep component dimensions in dp and typography in sp. Do not add a global density/font-scale multiplier; let accessibility font scaling work and allow text-bearing controls to grow.
- Reuse existing components before adding variants.
- Apply card, raised-action and selected-segment shadows through `Modifier.dropShadow` using the exact `YardShadows` radius, offset and color tokens.
- Do not restore old product screens, feature routes, modal sheets or business logic.
- Keep the UI state in the component/screen that owns it; do not introduce fake persistence.
- Use the supplied Inter family. The bundled TTF has an extra optical-size axis fixed at optical-size axis value 14 to match the reference web font's default optical sizing.
- Cards, raised actions and selected segmented items use `Modifier.dropShadow` with the reference blur radii, offsets and colors. Browser and Android rasterizers may still differ slightly at blur edges.
- Use 48dp minimum interactive targets, real system insets, and `YardAdaptiveGrid` minimum-width constraints.

## Local verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

CI/CD was not run as part of the design-system correction.
