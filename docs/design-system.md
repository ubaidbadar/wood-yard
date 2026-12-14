# Wood Yard UI design system

## Visual direction

A calm, warm light interface with a forest-green primary, charcoal text, white surfaces and restrained pastel accents. Preserve the established visual direction and use clear numeric hierarchy with generous spacing.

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
- When the theme is implemented, shared dimensions and spacing belong in theme tokens rather than repeated screen-local constants.

## Iconography

The supplied icon sheet is the source of truth for these 41 application icons:

home, layers, book, grid, plus, back, chev, truck, tag, saw, users, wallet, up, down, send, shield, bell, log, alert, phone, user, file, chart, lock, cloud, copy, check, share, search, x, edit, trash, calendar, download, filter, clock, scale, globe, settings, qr, printer.

- Each icon is a native Android VectorDrawable in `app/src/main/res/drawable/ic_<name>.xml`.
- Use a 24 × 24 viewport and a 1.75 px outline stroke.
- Keep rounded stroke caps and joins, transparent fill and the original path geometry.
- Use `WoodYardIcon` from `ui/icons/WoodYardIcons.kt`; its tint defaults to Compose `LocalContentColor`, so icons follow surrounding text.
- Use only the shared size tokens: 16dp (small pills), 18dp (chips), 20dp (buttons), 24dp (tabs/lists) and 28dp (round add action).
- The wrapper supplies an accessible name by default. Pass a null content description only for decorative icons or when nearby text already expresses the same meaning.
- Do not replace these icons with emoji, PNGs, Material icons or duplicated Compose path drawings.

## Project foundation

- `ui/icons` owns the icon registry and rendering wrapper.
- `ui/theme` is reserved for the future Compose theme implementation.
- `ui/components`, `ui/forms`, `ui/model` and the feature packages are reserved for future reusable UI and workflows.
- `domain` is reserved for pure Kotlin business rules.

The repository is currently a clean scaffold. Feature screens, theme implementation, form infrastructure, sample data and business calculations are intentionally absent. As features are added, build shared components only for recurring patterns and keep each feature's state and validation ownership explicit.
