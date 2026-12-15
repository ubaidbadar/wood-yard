# Wood Yard project instructions

Read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` before Android planning, implementation, review or QA. Follow its requirements and inspect affected code before changing it.

## Current repository state

- Single-module Kotlin / Jetpack Compose Android app in `:app`.
- Application namespace and package: `pk.woodyard`.
- The app is a clean foundation for a brand-new product.
- The launcher opens a temporary design-system gallery, not a product screen.
- The gallery previews the reusable components and all 41 supplied vector icons.
- Bottom navigation is a reusable visual component; selecting a tab only changes its selected appearance.
- There are no feature routes, business workflows, modal sheets, dialogs, backend calls, authentication or persistence.
- The shared money, weight, date and time formatters are retained as display-only utilities.

## Project structure

- `MainActivity.kt`: minimal entry point, preview shell and bottom navigation.
- `ui/theme`: canonical colors, typography, dimensions, spacing, shapes and shadow tokens.
- `ui/icons`: typed vector icon registry and Compose wrapper.
- `ui/components/YardComponents.kt`: cards, icon controls, standalone floating action button, tiles, settings/empty states and bottom navigation.
- `ui/components/YardFormComponents.kt`: reusable buttons, fields, chips, segmented controls, tags, notices, avatars, headers and sticky action footer.
- `ui/preview/DesignSystemPreview.kt`: temporary component and icon gallery; never treat it as a product screen.
- `domain/formatting/YardFormatters.kt`: shared display formatting only.
- `app/src/main/res/drawable/ic_*.xml`: supplied native vector icons.
- `app/src/main/res/font/inter_variable.ttf`: bundled Inter variable font.
- `app/src/main/assets/fonts/Inter-OFL.txt`: Inter SIL Open Font License.
- `docs/design-system.md`: reference contract.
- `.agent/skills/kotlin-android-excellence`: Kotlin and Android engineering standards.
- `app/src/test`: design-system and formatter regression tests.

Preserve the Gradle setup, CI/CD workflows, Android configuration, icons, design system and skills unless a task explicitly requires changing them. Do not dispatch CI/CD workflows unless requested.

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

- Do not copy Qist authentication, device-locker behavior, backend URLs, Firebase configuration, credentials or product logic into Wood Yard.
- Do not add fake APIs, sample records or local-only success states.
- Do not claim purchases, sales, payments, stock, invoices or category changes are saved until a real data source and persistence contract are implemented.
- Do not restore old feature screens, modal sheets, dialogs or navigation destinations.
- Add new app features only when the new product requirements are explicitly defined.

## Engineering expectations

- Follow the complete Kotlin Android excellence skill.
- Reuse the design system and existing components before creating new variants.
- Keep mutable state ownership clear and business rules in pure Kotlin where practical.
- Avoid deprecated APIs, speculative dependencies and unnecessary abstractions.
- Verify build, unit tests, lint and relevant device behavior when requested; report checks accurately.
- Never commit signing keys, service-account JSON, credentials or secrets.
