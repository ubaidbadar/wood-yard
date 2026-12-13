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
| Border | `#D0D4D0` | Inputs and separators |

## Shape and spacing

- Cards: 24dp radius; large hero cards: 30dp.
- Buttons: 18dp radius; input fields: 14dp radius.
- Screen horizontal inset: 18–20dp.
- Section spacing: 14–18dp.
- Interactive controls should retain at least 48dp touch targets.

## Shared components

- `YardCard`: consistent white card surface and internal padding.
- `YardPrimaryButton` / `YardSecondaryButton`: shared action sizing and shape.
- `YardIconTile`: pastel icon badge used by quick actions and activity rows.
- `YardPageHeader`: consistent back/title row.
- `YardReadOnlyField` / `YardNumberField`: measurement display and numeric entry.
- `YardBottomBar`: persistent home navigation and centered add action.

## Screen composition

Feature screens own their content and workflow state; shared primitives own recurring visual behavior. Do not duplicate card, field or button styling in feature files. The sawn-volume formula is implemented in the pure Kotlin domain function and tested independently of Compose.
