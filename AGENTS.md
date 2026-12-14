# Wood Yard project instructions

Read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` before Android planning, implementation, review or QA. Follow its requirements and inspect affected code before changing it.

## Current repository state

- Single-module Kotlin / Jetpack Compose Android scaffold in `:app`.
- Application namespace and package: `pk.woodyard`.
- Previous feature screens and prototype data were intentionally removed before the rebuild.
- The current branch contains the nine supplied Compose screen implementations, a lightweight screen router and pure wood measurement calculations.
- Runtime business data and persistence are not connected. Use empty states in runtime routes; keep sample fixture values inside Compose previews only. Do not claim local-only saves.

## Project structure

- `MainActivity.kt`: minimal Android entry point.
- `ui/theme`: canonical design tokens, typography and Material 3 theme.
- `ui/icons`: typed vector icon registry and Compose wrapper.
- `app/src/main/res/drawable/ic_*.xml`: supplied native VectorDrawable assets.
- `app/src/main/res/font/inter_variable.ttf`: bundled Inter variable font.
- `app/src/main/assets/fonts/Inter-OFL.txt`: bundled Inter SIL Open Font License.
- `domain/formatting`: shared presentation formatters for money, wood weight, date and time.
- Feature screens: `ui/home`, `ui/entry`, `ui/sale`, `ui/calculator`, `ui/woodin`, `ui/stock` and `ui/categories`.
- Shared UI packages: `ui/components`, `ui/forms` and `ui/model`.
- `WoodYardApp.kt`: small route owner for the supplied screens; do not add a second navigation system.
- Preserve the original Gradle setup, CI/CD workflows, Android configuration and `.agent/skills` unless a task explicitly requires changing them.

## Mandatory visual system

The supplied [Lakri design system](docs/design-system.md) is the single source of truth. Do not approximate it with default Material 3 styling.

- Use the bundled Inter family and `YardTypography`; no additional font families.
- Use `YardColors`, `YardSpacing`, `YardDimensions`, `YardRadii`, `YardShapes` and `YardShadows`; do not hard-code colors or routine dimensions in screens.
- Keep tabular figures for numeric values.
- The reference defines a light palette only. Do not add dynamic colors or invent a dark theme.
- Use `YardFormatters` for money, weight, date and time display.
- Use `WoodYardIcon` and the 41 supplied VectorDrawable resources; do not use emoji, PNG icon replacements or a second icon library.
- Keep standalone icon accessibility labels; pass null only for decorative icons or icons duplicated by adjacent text.
- Reuse the canonical controls in `ui/components`: `YardPrimaryButton`, `YardSecondaryButton`, `YardIconButton`, `YardFloatingActionButton`, `YardInputField`, `YardChip`, `YardSegmentedControl` and `YardAvatar`.
- Reuse `YardCard`, `YardHeroCard`, `YardMetricTile`, `YardListRow`, `YardStatusPill`, `YardProgressBar`, `YardNotice`, `YardSuccessToast` and `YardEmptyState` for card, list and feedback patterns.
- Reuse `YardHomeHeader`, `YardBackHeader`, `YardPageHeader`, `YardBottomNavigation`, `YardScreenContent` and `YardBottomActionBar` for navigation and page layout.
- Do not use raw Material 3 controls directly in feature screens when a matching Yard component exists. Extend the canonical component rather than creating screen-specific copies.
- Keep form values controlled by the feature owner; shared fields own focus/visual state only.
- Use `YardScrollablePage` for scrollable content with a sticky bottom slot, `YardAdaptiveFieldPair` for two-column forms, and `YardSearchField` for search. Extend these canonical components rather than adding screen-local copies.
- Use dp for geometry and sp for typography. Do not multiply every dimension by screen width or scale the entire UI as a bitmap. Adapt layouts at width breakpoints, cap large-screen content width, and let text wrap.
- Keep a 320dp preview and a 1.3x font-scale preview for every new or materially changed screen.

## Product boundaries

- Do not copy Qist authentication, device-locker behavior, backend URLs, Firebase configuration, credentials or product logic into Wood Yard.
- Do not add fake APIs, sample records or local-only success states that look persisted.
- Do not claim purchases, sales, payments, stock, invoices or category changes are saved until a real data source and persistence contract are implemented.
- Photo upload, QR verification, WhatsApp delivery, printing, cutting and stock adjustment remain unimplemented until their requirements and integrations are defined.

## Engineering expectations

- Follow the complete Kotlin Android excellence skill.
- Reuse the design system and existing components before creating new variants.
- Keep mutable state ownership clear and business rules in pure Kotlin where practical.
- Avoid deprecated APIs, speculative dependencies and unnecessary abstractions.
- Verify build, unit tests, lint and relevant device behavior; report checks accurately.
- Never commit signing keys, service-account JSON, credentials or secrets.
