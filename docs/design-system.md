# Lakri / Wood Yard design system

This document is the implementation contract for the supplied design-system HTML. Do not approximate these values with default Material 3 tokens or add a second visual language.

## Typography

**Inter only.** The app bundles the official Inter 4.1 variable TTF so text renders offline and does not depend on a network font request. The font is licensed under SIL Open Font License 1.1; its license is included in `app/src/main/assets/fonts/Inter-OFL.txt`.

| Role | Size / line height | Weight |
|---|---:|---:|
| Display | 36 / 44 sp | 700 |
| Title | 28 / 36 sp | 700 |
| Heading | 20 / 28 sp | 600 or 700 |
| Body | 16 / 22 sp | 400, 500 or 600 |
| Small | 14 / 20 sp | 400 or 500 |
| Label | 12 / 16 sp | 600 |
| Button label | 16 / 22 sp | 600 |

- Use tabular figures (`tnum`) for numeric alignment.
- Display and title use the reference's -0.02em tracking.
- Variable Inter weights 400, 500, 600 and 700 are explicitly registered.
- Android 8.0+ uses bundled Inter. API 24–25 use the platform sans-serif fallback because Android variable-font support starts at API 26; minSdk is intentionally not raised just to change font behavior on those older devices.
- Do not add another font family or use system Roboto for Compose text.

## Color palette

| Token | Hex | Usage |
|---|---|---|
| Background | `#F4F1EA` | Page canvas |
| Surface | `#FFFFFF` | Cards, fields and sheets |
| Ink | `#14201A` | Main text |
| Muted | `#5E6B63` | Supporting text |
| Primary | `#14442E` | Primary actions and active states |
| Card border | `#ECE8DE` | Card outlines and separators |
| Control border | `#D5D0C3` | Secondary controls and chips |
| Field border | `#E3DED2` | Fields and icon buttons |
| Segmented track | `#E8E4D9` | Segmented-control background |
| Positive surface | `#E1EDE5` | Positive/selected state |
| Warning surface | `#FFF1D6` | Warning notice |
| Warning text | `#7A4300` | Warning content |
| Amber surface | `#FBE8C8` | Amber category tag |
| Neutral surface | `#ECE8DE` | Neutral category tag |
| Destructive surface | `#FADCD5` | Destructive state |
| Destructive text | `#8A1F14` | Destructive content |

No dark palette or dynamic-color behavior is defined by the reference. Keep the app on this light palette unless a new design specification is supplied.

## Spacing scale

Only these shared spacing steps are allowed for routine gaps, padding and margins:

`4, 8, 12, 16, 24 dp`

- Page left/right inset: 16 dp.
- Page top space: 52 dp.
- Common card content gap: 12 dp.
- Common horizontal groups: 8 dp.
- Avoid arbitrary per-screen spacing values; extend the shared token set only when a real design requirement is approved.

## Corner radius

| Role | Radius |
|---|---:|
| Tag | 8 dp |
| Segment | 12 dp |
| Control | 16 dp |
| Card | 20 dp |
| Hero | 24 dp |
| Round | Full / circle |

## Component dimensions

| Component | Dimension |
|---|---:|
| Minimum touch target | 44 dp |
| Interactive control target | 48 dp |
| Chip, icon button, header | 44 dp |
| List icon circle | 40 dp |
| Standard field | 56 dp |
| Large-number field | 80 dp |
| OTP digit | 64 dp |
| Table cell | 48 dp |
| Primary / secondary button | 56 dp |
| Segmented control | 52 dp |
| Avatar | 56 dp |
| Bottom tab bar | 84 dp |
| Bottom tab content (excluding system inset) | 60 dp |
| Bottom navigation action slot | 64 dp |
| Action tile minimum height | 104 dp |
| Entry option minimum height | 136 dp |
| Settings row minimum height | 64 dp |
| Entry / empty-state icon container | 48 dp |
| Responsive content maximum | 520 dp |
| Page horizontal inset | 16 dp |
| Page top space | 52 dp |

## Shadows

| Role | Shadow |
|---|---|
| Card | `0 8px 24px rgba(20,32,26,0.05)` |
| Raised action | `0 8px 20px rgba(20,68,46,0.35)` |
| Segmented selected knob | `0 1px 3px rgba(20,32,26,0.15)` |

The equivalent Compose shadow colors and elevations are centralized in `YardShadows`. Responsive screens use a shared 520 dp content maximum and the page inset token.

## Writing and number formatting

These are the display conventions implemented by the original shared display formatters.

- Money: `Rs 75,000`; group thousands with commas.
- Negative and positive signs: use the true minus sign `−` and plus sign `+`, not a hyphen.
- Wood weight: `40 munn 30 kg`; decimal equivalent `40.75 munn`; metric equivalent `1,630 kg`. The display conversion uses 40 kg per munn.
- Dates: `13 Dec 2026`.
- Times: `4:12 pm`.
- Action labels describe the outcome, e.g. `Save & send invoice`; avoid vague labels such as `Submit` when the action can be named precisely.

Use `YardFormatters` for shared money, weight, date and time display. Keep business calculations and persistence in their actual owners.

## Iconography

- Use the 41 supplied native VectorDrawable XML assets in `app/src/main/res/drawable`.
- Use `WoodYardIcon` and `YardIcon`; do not introduce emoji, raster replacements, duplicate path drawings or a second icon library.
- Preserve the 24 × 24 viewport, 1.75 px stroke, round caps/joins and transparent fill.
- Use the shared icon size tokens (16, 18, 20, 24 and 28 dp).
- Provide an accessible content description for standalone icons; use null only for decorative icons or when adjacent text already conveys the same meaning.

## Implementation map

- `ui/theme/YardTokens.kt`: exact colors, spacing, dimensions, radii, shapes and shadow tokens.
- `ui/theme/YardTypography.kt`: bundled Inter family, exact type scale and Material 3 typography mapping.
- `ui/theme/WoodYardTheme.kt`: fixed light Material 3 color scheme and shape mapping.
- `ui/icons/WoodYardIcons.kt`: typed vector icon registry and Compose wrapper.
- `ui/components/YardComponents.kt`: reusable UI components and bottom navigation.
- `domain/formatting/YardFormatters.kt`: shared display formatting.
- `ui/preview/DesignSystemPreview.kt`: temporary component and icon gallery; not a product screen.

Every screen and shared component must consume these centralized tokens. Do not add feature-specific code to the showcase screen.
