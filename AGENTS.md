# Wood Yard project instructions

Read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` before Android planning, implementation, review or QA. Follow its requirements and inspect affected code before changing it.

## Current repository state

- Single-module Kotlin / Jetpack Compose Android app in `:app`.
- Application namespace and package: `pk.woodyard`.
- The app is intentionally reduced to a UI foundation preview.
- The temporary design-system gallery displays the retained shared components and all 41 supplied vector icons; it is not a product screen.
- The existing bottom navigation remains visible as part of the preview.
- All feature screens, modal sheets, dialogs, product routes and feature-specific business implementation have been removed. The original shared display formatters remain.
- No business API, database, persistence, authentication, transaction history or saved business profile is connected.
- All showcased actions are visual only; they must not imply that a business record was created or saved.

## Project structure

- `MainActivity.kt`: minimal app entry point, design-system preview shell and bottom navigation.
- `ui/theme`: canonical design tokens, typography and Material 3 theme.
- `ui/icons`: typed vector icon registry and Compose wrapper.
- `ui/components/YardComponents.kt`: shared cards, icon badges/buttons, action tiles, settings rows, empty states and bottom navigation.
- `ui/preview/DesignSystemPreview.kt`: temporary neutral component and icon gallery, not a product screen.
- `app/src/main/res/drawable/ic_*.xml`: supplied native VectorDrawable assets.
- `app/src/main/res/font/inter_variable.ttf`: bundled Inter variable font.
- `app/src/main/assets/fonts/Inter-OFL.txt`: bundled Inter SIL Open Font License.
- `docs/design-system.md`: visual system contract.
- `.agent/skills/kotlin-android-excellence`: Kotlin and Android engineering standards.
- `domain/formatting/YardFormatters.kt`: original shared display formatters; no persistence or feature state.
- `app/src/test`: design-system, icon-registry and formatter checks.
- Do not restore old feature packages, navigation destinations or modal implementations. Add new feature code only from new requirements.

Preserve the original Gradle setup, CI/CD workflows, Android configuration, icons, design system and skills unless a task explicitly requires changing them. Do not dispatch CI/CD workflows unless requested.

## Mandatory visual system

The supplied Lakri design system in `docs/design-system.md` is the single source of truth. Do not approximate it with default Material 3 styling.

- Use the bundled Inter family and `YardTypography`; no additional font families.
- Use `YardColors`, `YardSpacing`, `YardDimensions`, `YardRadii`, `YardShapes` and `YardShadows`; do not hard-code colors or routine dimensions in screens.
- Keep tabular figures for numeric values. Use `YardFormatters` for shared money, weight, date and time display.
- The reference defines a light palette only. Do not add dynamic colors or invent a dark theme.
- Use `WoodYardIcon` and the 41 supplied VectorDrawable resources; do not use emoji, PNG icon replacements or a second icon library.
- Keep standalone icon accessibility labels; pass null only for decorative icons or icons duplicated by adjacent text.

## Product boundaries

- Do not copy Qist authentication, device-locker behavior, backend URLs, Firebase configuration, credentials or product logic into Wood Yard.
- Do not add fake APIs, sample records or local-only success states.
- Do not claim purchases, sales, payments, stock, invoices or category changes are saved until a real data source and persistence contract are implemented.
- Photo upload, QR verification, WhatsApp delivery, printing, cutting and stock adjustment remain unimplemented until their requirements and integrations are defined.

## Engineering expectations

- Follow the complete Kotlin Android excellence skill.
- Reuse the design system and existing components before creating new variants.
- Keep mutable state ownership clear and business rules in pure Kotlin where practical.
- Avoid deprecated APIs, speculative dependencies and unnecessary abstractions.
- Verify build, unit tests, lint and relevant device behavior when requested; report checks accurately.
- Never commit signing keys, service-account JSON, credentials or secrets.
