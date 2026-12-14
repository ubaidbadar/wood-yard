# Lakri / Wood Yard design system

This document is the implementation contract for the supplied HTML references: `DS_Icons`, `DS_Colors`, `DS_Type`, `DS_Controls`, `DS_Cards` and `DS_Navigation`. The HTML/CSS is the visual source of truth. Do not replace it with default Material 3 styling or a second visual language.

## Typography

**Inter only.** The app bundles the official Inter 4.1 variable TTF so text renders offline. The SIL Open Font License is included in `app/src/main/assets/fonts/Inter-OFL.txt`.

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
- Display and title use -0.02em tracking.
- Android 8.0+ uses bundled Inter. API 24–25 use the platform sans-serif fallback because variable-font support starts at API 26.
- Do not add another font family or use system Roboto for Compose text.

## Color palette

| Token | Hex | Usage |
|---|---|---|
| Background | `#F4F1EA` | Page canvas |
| Surface | `#FFFFFF` | Cards, fields, sheets and navigation |
| Ink | `#14201A` | Main text and dark confirmation |
| Muted | `#5E6B63` | Supporting text and inactive navigation |
| Primary | `#14442E` | Primary actions and active states |
| Primary pressed | `#0E3322` | Pressed primary action |
| Primary disabled | `#B9C4BD` | Disabled primary action |
| Card border | `#ECE8DE` | Card outlines, separators and navigation top line |
| Control border | `#D5D0C3` | Secondary controls and chips |
| Field border | `#E3DED2` | Fields and icon buttons |
| Segmented track | `#E8E4D9` | Segmented-control background |
| Positive surface | `#E1EDE5` | Positive/selected state |
| Positive value | `#17694A` | Positive money/value |
| Warning surface | `#FFF1D6` | Warning notice |
| Warning text | `#7A4300` | Warning content |
| Amber surface | `#FBE8C8` | Amber category tag |
| Neutral surface | `#ECE8DE` | Neutral category tag and disabled field |
| Progress amber | `#E8A93B` | Estimated quantity in progress bar and brand mark |
| Progress remainder | `#DAD5C8` | Progress bar remainder |
| Hero supporting text | `#C4D8CB` | Text on dark hero card |
| Destructive surface | `#FADCD5` | Destructive state |
| Destructive text | `#8A1F14` | Error/destructive content |

No dark palette or dynamic-color behavior is defined by the reference. Keep the app on the supplied light palette.

## Spacing and geometry

Routine spacing is limited to `4, 8, 12, 16, 24 dp`.

| Element | Exact reference geometry |
|---|---|
| Page | 390dp reference width, 52dp top inset, 16dp horizontal inset, 12dp vertical gap; 12dp horizontal inset below 360dp and 840dp max content width on larger displays |
| Primary / secondary button | 56dp height, 16dp radius, 16sp/600, 8dp icon gap, 20dp icon |
| Icon button | 44 × 44dp, circular, 1dp field-border, 24dp icon |
| Chip | 44dp height, 22dp radius, 12dp horizontal inset, 14sp/500 |
| Segmented control | 52dp height, 16dp radius, 4dp inset, selected 12dp radius |
| Standard field | 56dp height at default font scale, grows with system font scale; 16dp horizontal inset, 16dp radius, 1dp border |
| Large-number field | 80dp height, 28sp/700 value |
| Compact grid field | 48dp height, 12dp horizontal inset; three-column grid is 1fr / 72dp / 72dp with 8dp gaps |
| Card | White, 20dp radius, 16dp inset, 12dp internal gap, 1dp border |
| Hero card | Primary, 24dp radius, 20dp inset, subtle diagonal 2dp/14dp stripe |
| Metric tile | Standard card, 4dp label/value gap, 20sp/700 value |
| List icon | 40dp circle, 12dp row gap |
| Status pill | 8dp radius, 2dp vertical / 8dp horizontal inset, 12sp/600 |
| Avatar | 56dp circle, 4dp label gap; selected outline 2dp |
| Bottom navigation | 84dp total, 24dp bottom inset, five places with a 56dp raised centre action |
| Navigation item | 64dp width, 56dp content height, 24dp icon, 12sp label, 2dp icon/label gap |
| Bottom action area | White, 1dp top border, 12dp top / 16dp horizontal / 24dp bottom inset, 8dp item gap; supports one or two secondary actions |
| Home brand mark | 36dp square, 10dp radius |
| Header | 44dp height at default font scale, grows with system font scale; 8dp back/title gap |

## Shadows

- Card: CSS `0 8px 24px rgba(20,32,26,0.05)`.
- Raised action: CSS `0 8px 20px rgba(20,68,46,0.35)`.
- Segmented selected item: CSS `0 1px 3px rgba(20,32,26,0.15)`.

Shadow rendering is platform-dependent in Compose; the centralized colors and elevations are set to the reference values.

## Buttons and fields

- Primary: full width by default, `#14442E`, white label/icon, 56dp, 16dp corners. Pressed is `#0E3322`; disabled is `#B9C4BD`.
- Secondary: white, `#14442E` label/icon, 1dp `#D5D0C3` border, same size as primary.
- One main action per screen. Labels name the outcome (e.g. `Save & send invoice`).
- Field label sits inside the control above the value: 12sp muted label, 16sp/600 value.
- Focus uses primary border; error uses destructive border and 14sp supporting text; disabled uses neutral surface and muted content.
- Large-number field uses 28sp/700; compact grid field is 48dp high.
- Chips are white with a control border; selected chips use primary/white.
- Segmented control uses a `#E8E4D9` track, 4dp inset, white selected segment and subtle selected shadow.

## Cards, rows and messages

- Standard cards are white with 20dp corners, 16dp inset, 12dp content gap, `#ECE8DE` border and the specified soft shadow.
- Hero card uses primary green, 24dp corners, 20dp inset, 12dp content gap, the standard soft card shadow, diagonal low-opacity stripes, muted light supporting text and a 36sp/700 value.
- Metric tiles use a 4dp label/value gap.
- List rows use 40dp icon circles, 8dp row gaps, 16sp/500 title and 14sp supporting text; separators use `#ECE8DE`.
- Status tags use 12sp/600, 8dp corners and 2×8dp padding.
- Warning notes use `#FFF1D6`, `#7A4300`, 16dp corners and 12dp inset; icon, emphasized text and trailing action are supported.
- Success confirmation uses `#14201A`, white content and 16dp corners.
- Empty states use a white card, 24dp inset, 56dp icon, centered title/copy and a named primary action.
- Progress track remainder is `#DAD5C8`; recorded cutting is primary and estimated quantity is amber.

## Navigation and layout

- The bottom bar always has five places: Home, Stock, raised New action, Ledger, More.
- Four destinations are 64dp wide; the raised centre action is 56dp with a 4dp white border, 28dp circle and specified green shadow.
- Selected destination is primary/700; inactive destinations are muted/500.
- Back icon button is 44dp circular; page title is 28sp/700.
- Home header uses the supplied 36dp brand mark, 14sp date, 20sp/700 title and 44dp notification icon button.
- Sticky action bar supports one primary button, helper text, primary + secondary, or primary + two secondary actions.

## Responsive behavior and previews

The 390dp HTML screen is a reference, not a fixed device canvas. All screen geometry is expressed in dp and text in sp; do not scale every dimension by a screen-width ratio.

- Content is centered and capped at 840dp on tablets/foldables. Phone horizontal inset is 12dp below 360dp and 16dp otherwise.
- Two-field forms use `YardAdaptiveFieldPair`; fields stack when two minimum-width columns no longer fit.
- Four-field calculator rows become two rows on narrow phones. Dashboard quick actions and stock categories adapt their column count.
- Text fields, headers and bottom navigation respond to system font scale. Scrollable content remains independent from sticky bottom actions and IME padding.
- Every screen preview includes 320dp, 360dp at 1.3x font scale, and 390dp reference variants.

## Implementation map

- `ui/theme/YardTokens.kt`: exact palette, spacing, geometry, shapes and shadow values.
- `ui/theme/YardTypography.kt`: bundled Inter and type scale.
- `ui/theme/WoodYardTheme.kt`: fixed light Material 3 theme.
- `ui/icons/WoodYardIcons.kt`: typed 41-icon vector registry.
- `ui/components/YardButtons.kt`: primary, secondary, icon and raised actions.
- `ui/components/YardFields.kt`: controlled standard, compact and large-number fields, search and adaptive field pairs, plus the exact 1fr/72dp/72dp input grid.
- `ui/components/YardSelectionControls.kt`: chips, segmented control and avatar selector.
- `ui/components/YardCards.kt`: cards, hero, metric tiles, section labels, amount rows, tabular amount text, icon/initial list rows, pills, progress, positive/warning notices and empty states.
- `ui/components/YardWoodArtwork.kt`: reusable wood-grain artwork and dashboard / entry action tiles.
- `ui/components/YardNavigation.kt`: headers, five-place bottom bar, responsive scroll page and sticky action bar.
- `ui/components/YardComponentPreviews.kt`: 390dp Compose preview gallery.
- `domain/formatting/YardFormatters.kt`: shared money, weight, date and time formatting.

Every feature screen must use these components and tokens rather than recreating their styles locally.
