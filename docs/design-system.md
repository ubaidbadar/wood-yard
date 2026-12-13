# Wood Yard UI design system

## Visual direction

A calm, warm light interface with a forest-green primary, charcoal text, white surfaces and restrained pastel accents. The reference uses large rounded surfaces, generous spacing and clear numeric hierarchy.

## Tokens

| Token | Value | Use |
|---|---|---|
| Background | `#F5F4F1` | Screen canvas |
| Surface | `#FFFFFF` | Cards and sheets |
| Ink | `#18211D` | Primary text |
| Muted | `#68716C` | Supporting text |
| Primary | `#155A43` | Primary actions and active navigation |
| Mint | `#E5F1EB` | Sales / positive actions |
| Peach | `#F5E8DD` | Supplier / wood-in actions |
| Blue soft | `#E5EFF8` | Receive-money actions |
| Lavender | `#F0EAF8` | Measurement actions |
| Pink | `#FBE8E6` | Payment / labour actions |
| Low-stock surface | `#F8EBDD` | Stock below its configured threshold |
| Border | `#D0D4D0` | Inputs and separators |

## Shape and spacing

- Cards: 24dp radius; large hero cards: 30dp.
- Buttons: 18dp radius; input fields: 14dp radius.
- Screen horizontal inset: 18–20dp.
- Section spacing: 14–18dp.
- Interactive controls should retain at least 48dp touch targets.
- Shared dimensions and spacing belong in `YardSizes` and `YardSpacing`, not repeated screen-local constants.

## Shared components

- `YardCard`: consistent surface, radius and internal padding.
- `YardPrimaryButton` / `YardSecondaryButton`: shared action sizing, shape and semantic variants.
- `YardIconTile`: pastel icon badge used by quick actions and activity rows.
- `YardPageHeader`: consistent back/title row.
- `YardReadOnlyField` / `YardInputField` / `YardNumberField`: shared measurement display and controlled entry.
- `YardSearchField`: controlled search field with internally managed clear affordance.
- `YardUnitSelector`: controlled unit value with per-instance menu state.
- `YardInfoBanner` / `YardAmountRow`: consistent explanatory and financial breakdown rows.
- `YardStickyFooter`: shared pinned action area.
- `YardModalBottomSheet`: shared modal shape, colors, drag handle and system-inset behavior.
- `YardWoodArtwork`: one Canvas renderer for the six wood/sawdust appearances; category artwork is not reimplemented in each feature.

## Forms and state ownership

- `YardFormState<T, F>` owns typed form values, field errors, validation, form-level errors, reset and duplicate-submit protection.
- Feature forms own their typed models and validation rules; screens bind values and callbacks to shared fields.
- Small transient presentation state (such as a unit menu or measurement sheet visibility) stays inside the component/screen that owns that interaction.
- No remote query/mutation infrastructure is added until a real repository/API contract exists.

## Screen composition

Feature screens own their content and workflow state; shared primitives own recurring visual behavior. Do not duplicate card, field, button, wood texture or overlay styling in feature files. Timber formulas, supplier settlement and stock valuation live in pure Kotlin domain functions and are verified independently of Compose.
