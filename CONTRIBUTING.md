# Contributing to Wood Yard

Wood Yard is open source under the MIT License, and contributions from anyone are welcome.

## How to contribute

1. Fork this repository.
2. Create a branch in your fork for your change.
3. Make your change, keeping it focused on one thing.
4. Run the local checks:

   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:lintDebug
   ```

5. Open a pull request against the `main` branch of this repository and describe what you changed and why.

CI runs automatically on every pull request.

## Guidelines

- Reuse the existing Lakri design-system tokens and components; do not hard-code colors, radii, spacing or type styles in new screens. See `docs/design-system.md`.
- Keep pull requests small and reviewable.
- Never commit secrets: no signing keystores, passwords, service-account JSON, API keys or `.env` files.
- By contributing, you agree that your contribution is licensed under the MIT License.

## Reporting issues

Open a GitHub issue with steps to reproduce, expected behavior, and actual behavior.
