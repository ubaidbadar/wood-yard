# Lakri / Wood Yard design system

This document is the implementation contract for the supplied `DS_Type.dc.html` and `DS_Controls.dc.html`. Their CSS and inline styles are the source of truth. Reproduce the values in native components rather than copying the HTML into the Android app.

## Typography

**Inter only**, with the CSS fallback to system sans-serif on Android versions that cannot load the bundled variable font.

| Role | Size / line height | Weight | Tracking |
|---|---:|---:|---:|
| Display | 36 / 44 sp | 700 | 0 |
| Page title | 28 / 36 sp | 700 | -0.02em (-0.56sp) |
| Heading | 20 / 28 sp | 600 or 700 | 0 |
| Body | 16 / 22 sp | 400, 500 or 600 | 0 |
| Small | 14 / 20 sp | 400 or 500 | 0 |
| Label | 12 / 16 sp | 600 | 0 |
| Section label | 12 / 16.8 sp | 600 | 0.06em (0.72sp) |
| Button | 16 / 22 sp | 600 | 0 |
| Navigation | 12 / 16.8 sp | 500; selected 700 | 0 |
| Field label | 12 / 16.8 sp | 400 | 0 |
| Field value | 16 / 20.8 sp | 600 | 0 |
| Large number field | 28 / 33.6 sp | 700 | 0 |
| Chip / segmented | 14 / 19.6 sp | 500; selected segment 700 | 0 |

- Use tabular figures for numeric values.
- The title tracking comes from `letter-spacing: -0.02em`; the 36px display sample has no tracking.
- The HTML font files are Inter 4.001 with the `wght` axis. The bundled Android TTF is also Inter 4.001 and has an additional `opsz` axis; the app pins `opsz` to axis value 14 so it does not automatically optically resize large text.
- The source font build and bundled TTF build have different upstream git revision identifiers. They share the same Inter release version; exact binary identity is not claimed.
- Android 8.0+ uses the bundled font. API 24–25 use the system sans-serif fallback, matching the CSS fallback behavior.

## Colors

| Token | Hex | Usage |
|---|---|---|
| Background | `#F4F1EA` | Page canvas |
| Surface | `#FFFFFF` | Cards, fields and sheets |
| Ink | `#14201A` | Main text |
| Muted | `#5E6B63` | Supporting text |
| Primary | `#14442E` | Primary actions and selected states |
| Primary pressed | `#0E3322` | Pressed primary button |
| Primary disabled | `#B9C4BD` | Disabled primary button |
| Card border | `#ECE8DE` | Card outlines and separators |
| Control border | `#D5D0C3` | Secondary controls and chips |
| Field border | `#E3DED2` | Inputs and icon buttons |
| Segmented track | `#E8E4D9` | Segmented-control background |
| Positive surface | `#E1EDE5` | Positive / selected state |
| Warning surface | `#FFF1D6` | Warning notice |
| Warning text | `#7A4300` | Warning content |
| Amber surface | `#FBE8C8` | Amber tag |
| Neutral surface | `#ECE8DE` | Neutral tag |
| Destructive surface | `#FADCD5` | Destructive state |
| Destructive text | `#8A1F14` | Destructive content |

No dark palette or dynamic-color behavior is defined.

## Spacing

Routine spacing values: **4, 8, 12, 16 and 24 dp**.

| Token | Value |
|---|---:|
| XXS | 4 |
| XS | 8 |
| SM | 12 |
| MD | 16 |
| LG | 24 |

Additional source-specific layout gaps are 2dp between navigation icon and label, and 40dp between the two columns in the desktop design-system artboard. Use those only in the matching components/layouts.

## Corner radii

| Role | Radius |
|---|---:|
| Tag / status pill | 8 dp |
| Segmented selected item | 12 dp |
| Control / input / button / notice | 16 dp |
| Card | 20 dp |
| Hero | 24 dp |
| Chip / avatar / circular icon button | Full circle |

## Dimensions

| Component | Dimension |
|---|---:|
| Minimum visual touch target | 44 dp |
| Android interactive touch target | 48 dp |
| Chip / icon button / header | 44 dp |
| List icon circle | 40 dp |
| Standard field | 56 dp |
| Focus / error field outline | 2 dp total visible outline |
| Large-number field | 80 dp |
| OTP digit | 64 dp |
| Table-cell field | 48 dp |
| Primary / secondary button | 56 dp |
| Segmented control | 52 dp |
| Avatar | 56 dp |
| Bottom navigation total | 84 dp at a 24dp navigation inset |
| Bottom navigation content | 59 dp |
| Navigation tab item | 64 × 56 dp |
| Floating navigation action / standalone FAB | 56 × 56 dp |
| Switch track | 52 × 32 dp |
| Switch thumb | 24 × 24 dp |
| Switch thumb inset | 4 dp |
| Raised action lift | 14 dp |
| Action tile minimum height | 104 dp |
| Entry option minimum height | 136 dp |
| Settings row minimum height | 64 dp |
| Entry / empty-state icon container | 48 dp |
| Responsive content maximum | 520 dp |
| Page horizontal inset | 16 dp |
| Page top space | 52 dp |
| Table grid fixed columns | 72 dp |
| Hairline border | 1 dp |
| Avatar selection border | 2 dp |
| Floating navigation button border | 4 dp |
| Status-tag vertical padding | 2 dp |
| Bottom action safe area | 24 dp |

The navigation reference is `height:84px; padding-bottom:24px; border-top:1px`. Its inner content is therefore 59px. Android uses the actual navigation-bar inset instead of hard-coding 24dp, so the total bar height adapts to gesture and three-button navigation. With a 24dp inset, it totals 84dp.

The five navigation children are four 64×56 tab items and one 56×56 FAB, arranged with `space-around`. The FAB is lifted 14dp relative to the navigation content's center. Navigation labels are 12/16.8, weight 500 normally and 700 when selected, with a 2dp icon-label gap.

## Shadows

| Role | CSS reference | Color |
|---|---|---|
| Card | `0 8px 24px` | `rgba(20,32,26,0.05)` |
| Raised action | `0 8px 20px` | `rgba(20,68,46,0.35)` |
| Segmented selected item | `0 1px 3px` | `rgba(20,32,26,0.15)` |

The Compose components use `Modifier.dropShadow` with the reference blur radius, offset, color and component shape: 24dp / (0, 8dp) for cards, 20dp / (0, 8dp) for the raised action and 3dp / (0, 1dp) for the selected segmented item. No extra spread is applied. The parameters are represented directly in `YardShadows`; Skia and browser CSS can still rasterize blur edges slightly differently, but the geometry and color inputs now match.

## Buttons and fields

The controls reference is the source of truth for button and field states.

- **Primary button:** 56dp high, 16dp radius, full width, 16/22sp semibold label, 20dp icon and 8dp icon-to-label gap. Default `#14442E`; pressed `#0E3322`; disabled `#B9C4BD` with white label.
- **Secondary button:** 56dp high, white fill, 1dp `#D5D0C3` border, 16dp radius, primary-colored label and the same icon/text geometry. The reference only specifies its default state; the implementation uses a neutral surface while pressed and disabled.
- **Standard input:** 56dp high, 16dp horizontal padding, 16dp radius, white fill, 1dp `#E3DED2` border. Label sits inside at 12/16.8sp regular; value is 16/20.8sp semibold.
- **Focused input:** primary border plus a 1dp outer focus ring, represented by a 2dp visible outline.
- **Error input:** destructive `#8A1F14` border plus the same 1dp outer ring. Optional helper text is 14/19.6sp in destructive text.
- **Disabled input:** `#ECE8DE` fill with `#5E6B63` value text.
- **Trailing field icon:** 20dp; use the existing trailing-content slot so date, navigation and action affordances are not duplicated.
- **Large-number input:** 80dp high, 16dp horizontal padding, 28/33.6sp bold value.
- **Table-cell input:** 48dp high, 12dp horizontal padding; the grid's two fixed columns are 72dp.
- **Icon button:** 44dp circular visual, 1dp `#E3DED2` border, 24dp icon, hosted in a 48dp Android touch target.
- **Floating action button:** 56dp circle, 4dp white border, 28dp icon and the shared `0 8px 20px rgba(20,68,46,0.35)` shadow.
- **Switch:** 52×32dp track with 16dp radius, 24dp white thumb and 4dp inset. On uses primary green; off uses `#D5D0C3`.
- **Chips:** 44dp high, 22dp radius, 12dp horizontal padding, 14/19.6sp medium, 1dp `#D5D0C3` border; selected state uses primary fill and white text.
- **Segmented control:** 52dp high, `#E8E4D9` track, 16dp track radius, 4dp inner padding, 12dp selected radius, 14/19.6sp medium and 700 selected. Selected item uses white fill and the supplied 1/3px shadow.
- **Selectable avatar:** 56dp circle, 20/28sp initials, 14/19.6sp label with 4dp gap. Selected state uses `#E1EDE5` fill, 2dp primary border and primary initials/label.

The HTML mockup supplies button default/pressed/disabled states and input default/focus/error/disabled states. Only those source-defined values are treated as exact. The secondary pressed/disabled fills are a subdued implementation fallback because those states are not shown in the source.
## Reusable components

The shared component library contains:

- **Buttons:** reusable primary and secondary controls with pressed/disabled state handling, 56dp high, 16dp radius, 16/22 semibold text, 20dp icons and 8dp icon gap.
- **Fields:** controlled standard 56dp, large-number 80dp and table-cell 48dp inputs; focus/error/disabled states, optional inline helper text and a trailing-content slot.
- **Chips:** 44dp high, fully rounded, 12dp horizontal padding, optional 18dp leading icon and 14/19.6 medium.
- **Segmented control:** 52dp high, 16dp track radius, 4dp inner padding, 12dp selected-item radius, 14/19.6 text.
- **Status tags:** 8dp radius, 12/16.8 semibold, 2dp vertical and 8dp horizontal padding.
- **Warning notice:** 16dp radius, 12dp padding, 14/19.6 text.
- **Avatar:** 56dp circle with 2dp selection border, 20/28 initials and 14/19.6 label with 4dp gap.
- **Switch:** controlled 52×32dp switch with a 24dp thumb and 4dp inset.
- **Floating action button:** shared standalone 56dp circular action, also reused by bottom navigation.
- **Page header:** 44dp high, 28/36 title and 8dp action gap.
- **Bottom action bar:** surface background, 1dp top divider, 12dp top and 16dp horizontal padding; the Android navigation inset replaces the reference 24px safe-area padding.
- **Cards, metric cards, action tiles, entry option cards, settings rows, empty states, icon badges/buttons and bottom navigation.**

## Iconography

- Use the 41 supplied native VectorDrawable assets and the typed `YardIcon` registry.
- Preserve the 24×24 viewport, 1.75px stroke, round caps/joins and transparent fill.
- Shared icon sizes: 16, 18, 20, 24 and 28dp.
- Give standalone icons an accessibility description; use null only for decorative icons or when adjacent text conveys the same meaning.

## Implementation map

- `ui/theme/YardTokens.kt`: palette, spacing, dimensions, radii, shapes and shadow specs.
- `ui/theme/YardTypography.kt`: Inter family, type roles and Material 3 mapping.
- `ui/theme/WoodYardTheme.kt`: fixed light Material 3 scheme and shape mapping.
- `ui/icons/WoodYardIcons.kt`: typed vector icon registry and Compose wrapper.
- `ui/components/YardComponents.kt`: cards, icon buttons, floating action button, tiles, settings/empty states and bottom navigation.
- `ui/components/YardFormComponents.kt`: fields, buttons, chips, segmented control, tags, notices, avatars and footer.
- `ui/preview/DesignSystemPreview.kt`: temporary component gallery only.
- `domain/formatting/YardFormatters.kt`: shared money, weight, date and time display formatting.
