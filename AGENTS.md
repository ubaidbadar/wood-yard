# Wood Yard project instructions

Read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` before Android planning, implementation, review or QA. Follow its requirements and inspect affected code before changing it.

## Current repository state

- This is a single-module Kotlin/Jetpack Compose Android scaffold in `:app`.
- The application namespace and package are `pk.woodyard`.
- Feature screens, custom Compose theme implementation, prototype data, business calculations and feature tests have intentionally been removed. Do not assume product workflows are implemented.
- Keep the current scaffold buildable while adding features incrementally.

## Project structure

- `MainActivity.kt` is the minimal Android entry point.
- `ui/icons` contains the typed icon registry and Compose wrapper.
- `app/src/main/res/drawable/ic_*.xml` contains the supplied native vector icon assets.
- `ui/theme` is reserved for the future shared Compose theme; design tokens are documented in `docs/design-system.md`.
- Reserved feature packages: `ui/home`, `ui/entry`, `ui/sale`, `ui/calculator`, `ui/woodin`, `ui/stock` and `ui/categories`.
- Reserved shared packages: `ui/components`, `ui/forms` and `ui/model`.
- `domain` is reserved for pure Kotlin business rules.
- `app/src/test` mirrors the source package structure for future tests.
- Preserve the original Gradle setup, CI/CD workflows, documentation and `.agent/skills` unless a task explicitly requires changing them.

## Icon contract

- Use the 41 supplied VectorDrawable assets and the `WoodYardIcon` Compose wrapper; do not introduce emoji, raster replacements, Material icon substitutes or duplicate path definitions.
- Keep the 24 × 24 viewport, 1.75 px stroke, round caps/joins and transparent fill consistent with the source sheet.
- Use `YardIconSize` tokens (16, 18, 20, 24 or 28 dp) instead of arbitrary repeated sizes.
- The wrapper inherits `LocalContentColor` by default. Keep icon color aligned with surrounding text unless a semantic color is intentional.
- Standalone icons need a meaningful content description. Pass null only for decorative icons or when adjacent text already provides the same accessible name.

## Product boundaries

- Do not copy Qist authentication, device-locker behavior, backend URLs, Firebase configuration, credentials or product logic into Wood Yard.
- Do not add a fake API/query layer. Introduce repositories, persistence and shared query/mutation infrastructure only when real data contracts and operations are defined.
- Never claim purchases, sales, payments, stock, invoices or category changes are saved until a real data source and persistence contract are implemented.
- Photo upload, QR verification, WhatsApp delivery, printing, cutting and stock adjustment must remain unimplemented until their requirements and integrations are defined.

## Engineering expectations

- Follow the complete Kotlin Android excellence skill.
- Reuse documented design tokens and introduce centralized components as real features are added; avoid screen-specific duplicates.
- Keep mutable state ownership clear and business rules in pure Kotlin where practical.
- Avoid deprecated APIs, speculative dependencies and unnecessary abstractions.
- Verify build, lint, unit tests and relevant device behavior; report checks accurately.
- Never commit signing keys, service-account JSON, credentials or secrets.
