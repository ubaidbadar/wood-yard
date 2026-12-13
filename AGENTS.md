# Wood Yard project instructions

Read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` before Android planning, implementation, review or QA. Follow its requirements and inspect affected code before changing it.

## Project shape

- This is a single-module Kotlin/Jetpack Compose Android app in `:app`.
- The application namespace and package are `pk.woodyard`.
- Shared visual tokens live in `ui/theme`; reusable controls, artwork and overlays live in `ui/components`.
- Feature screens live under `ui/home`, `ui/entry`, `ui/sale`, `ui/calculator`, `ui/woodin`, `ui/stock` and `ui/categories`.
- Typed shared form state lives in `ui/forms`; reusable UI models and reference-only preview data live in `ui/model`.
- Keep timber measurements, settlement calculations and stock valuation pure Kotlin in `domain`.

## Product boundaries

- Do not copy Qist authentication, device-locker behavior, backend URLs, Firebase configuration, credentials or product logic into Wood Yard.
- The current Wood Yard app is a UI prototype. Sample figures and local preview updates are not persisted or synchronized business records.
- Do not claim a sale, wood-in entry or category change is persisted until a real repository and backend/local data source are implemented.
- Photo picking/upload, history, cutting, stock adjustment, print and WhatsApp actions remain disconnected until their requirements and integrations are implemented.
- Do not add a fake API/query layer. Introduce shared query and mutation infrastructure only when real data sources and operations are added.

## Engineering expectations

- Reuse theme tokens, `YardFormState` and shared components instead of creating screen-specific duplicates.
- Keep one clear owner for mutable form state; use typed field identifiers and validation.
- Keep feature-specific validation with its form/domain and generic state/submission behavior in the shared form owner.
- Avoid deprecated APIs, speculative dependencies and unnecessary abstractions.
- Verify calculations with unit tests and report build, lint and device checks accurately.
- The main-branch Play Store workflow requires repository Actions secrets; never commit signing keys or service-account JSON.
