# Wood Yard project instructions

Read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` before Android planning, implementation, review or QA. Follow its requirements and inspect affected code before changing it.

## Project shape

- This is a single-module Kotlin/Jetpack Compose Android app in `:app`.
- The application namespace and package are `pk.woodyard`.
- Shared visual tokens live in `ui/theme`; reusable controls and layout primitives live in `ui/components`.
- Feature-specific screens live under `ui/home`, `ui/entry`, `ui/sale` and `ui/calculator`.
- Keep business calculations pure Kotlin in `domain` where practical.

## Product boundaries

- Do not copy Qist authentication, device-locker behavior, backend URLs, Firebase configuration, credentials or product logic into Wood Yard.
- Sample figures in the current UI are visual reference data only. Do not describe them as saved or synchronized business records.
- Do not claim a sale is persisted until a real repository and backend/local data source are implemented.
- Keep print and WhatsApp actions explicitly disconnected until their requirements and integration are implemented.

## Engineering expectations

- Reuse theme tokens and shared components instead of creating screen-specific duplicates.
- Keep one clear owner for mutable state; render screens from explicit values and callbacks.
- Avoid deprecated APIs, speculative dependencies and unnecessary abstractions.
- Verify calculations with unit tests and report build, lint and device checks accurately.
