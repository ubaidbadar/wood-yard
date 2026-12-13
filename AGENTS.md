# Wood Yard project instructions

These instructions apply to the entire repository, including fresh checkouts and future work.

## Read before working

Before planning, implementing, reviewing, or testing Android work, read the complete `.agent/skills/kotlin-android-excellence/SKILL.md` and follow it. Inspect the current repository, module boundaries, dependencies, existing conventions, and any local instructions before proposing or changing architecture.

The scaffold intentionally contains no application implementation or build configuration. Do not assume that the original project's product behavior, backend, authentication, package identifiers, or dependencies apply to Wood Yard. Establish Wood Yard requirements first and add only the pieces needed.

## Engineering expectations

- Prefer simple, idiomatic Kotlin and Android architecture.
- Reuse centralized state, form, API, UI, and feedback infrastructure when it exists; avoid duplicate implementations and unnecessary abstractions.
- Keep UI components reusable and consistent with the project's chosen design system.
- Make loading, success, empty, and error states explicit.
- Keep secrets, signing material, credentials, and real customer data out of source control.
- Avoid deprecated APIs and unnecessary dependency upgrades.

## Verification and handoff

Use the actual toolchain selected for this project. Run relevant formatting, unit, instrumentation, lint, and build checks as they become available. Clearly distinguish checks that passed, failed, or were not run; do not claim device or visual verification without performing it.
