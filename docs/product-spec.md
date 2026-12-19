# Bura product specification

This file records what the app does and why, including every place where the supplied design (`Bura Sawdust Business App.html`, 28 artboards) disagreed with itself or left something out, and what was decided.

## The business

A bura (sawdust) trader buys or collects sawdust, keeps it in warehouses and sells it by the truck to receivers (brick kilns, factories). Weight is in **munn**; 1 munn = 40 kg. Money is in rupees and is stored as whole paisa.

Three rules shown on the Plan screen drive the whole app:

1. **Every munn lives in one warehouse.** Stock is never "unassigned"; a delivery names the warehouse each truck was loaded from.
2. **Every move has a slip or a photo.** Entries can be saved without one, but they are flagged "No slip" and counted on Home and in reports.
3. **Advance goes down as you buy.** Money given to an arri is an advance; each purchase from that arri uses it up.

## People

- **Laborer:** carries or collects bura, loads trucks. Earns per munn. A statement shows earned and paid.
- **Receiver:** buys from you. A statement shows invoiced and received.
- **Arri:** a sawmill or furniture shop you buy from; holds your advance. A statement shows advance given and purchases.

People can be archived once their balance is settled; their history stays.

## Entries (all immutable)

| Entry | Effect |
| --- | --- |
| Buy | Stock in with cost, advance with that arri down by the total, optional carrying laborer earns. |
| Collect | Stock in at **zero material cost**; the laborer earns weight x rate. No arri and no advance. |
| Deliver | Stock out of one or more warehouses on one or more trucks; invoice to the receiver; optional loading laborer; paid-now part. |
| Move stock | Weight and its cost move between warehouses; optional truck rent counts as an expense. |
| Give advance | Raises an arri's advance. |
| Pay laborer | Reduces what a laborer is owed. |
| Receive payment | Reduces what a receiver owes (see allocation). |
| Expense | Truck rent, fuel, loading, warehouse rent, other; for one warehouse or the whole business. |
| Stock adjustment | A counted gain or loss with a reason (shrinkage, moisture, recount). A loss writes off cost. |

Buy and Collect are two separate flows on purpose: a purchase has a price and reduces an advance, a collection has only laborer earnings.

**Void.** An entry is never edited or deleted. Voiding sets `voidedAt`; the entry stays in history, marked, and is ignored by every balance, stock and report calculation. To correct a mistake, void it and record a new one.

**Stock guard.** A delivery, move or loss that needs more than a warehouse holds is refused with a message naming the shortfall, per warehouse.

## Calculations

- **Cost of stock:** weighted average per warehouse. Taking out weight takes out its proportional share of cost. Opening stock carries the cost entered when the warehouse is created.
- **Profit** for a period = sales - cost of the bura **sold** - laborer charges - expenses - stock losses. Bura bought but still in a warehouse is stock, not a cost.
- **Receiver allocation:** a receipt is applied to the invoice it names first, then to the oldest unpaid invoice. Anything beyond all invoices stays as credit.
- **Arri balance** = advance given - purchases. Negative means overdrawn (you owe the arri); the Home total never counts a negative as advance.
- **Per-warehouse reports** count sales and cost for what left that warehouse, share a delivery's sales by weight, and attribute expenses only to the warehouse they were entered against. Whole-business expenses appear only in the all-warehouses view.

## Invoices

Each delivery gets an invoice number (`D-0142`) and a verify code (`D0142-7XQ9KM`; no 0, O, 1, I or L). The invoice can be shared as PDF, over WhatsApp or as text. A receiver can check a code in the app, signed in or not. The public page shows who issued it, receiver, weight, trucks, total and the amount **paid when issued**; later payments are not published. Voiding the delivery marks the public page voided.

## Design problems found and how they were resolved

1. **Reports showed a profit of Rs 214,000 that is wrong.** The figures on the artboard (sales 738,000, purchases 695,000, laborers 96,000, expenses 71,000) give -124,000 if purchases are subtracted, so the number matches no formula. Profit now uses cost of bura sold (weighted average), as above, and the report states this in a note.
2. **Home said 1,240 munn in all warehouses while the Warehouses screen totalled 2,030.** Both now read the same calculation.
3. **Deliver said "owes Rs 31,200" while Rs 20,000 is paid now.** The remaining due is total minus paid now and is shown as such.
4. **The bottom bar in the repository was Home, Stock, Ledger, More; the design is Home, Stock, People, More.** The design wins; the history ("ledger") moved to More and People became a tab.
5. **Screen 6 (delivery with more than one city) is missing from the file.** Delivery supports several trucks, and each truck can be loaded from one or more warehouses, which covers it.
6. **Missing from the design and added:** a date on every entry (no future dates), the new-entry menu, warehouse detail, history with filters, entry detail and void, statements, stock adjustment, notifications as "Dues", settings (profile, data and sync, language, account), sign-in, create account, forgot password, account deletion, first-run setup, empty, loading, error and validation states, insufficient-stock handling, and opening-stock cost.

## Language and numbers

English and Urdu with right-to-left layout, switched in More. Money, weights and dates always use Western digits, in the app, in PDFs and in CSV files. PDF text is shaped for right-to-left when the language is Urdu.

## Data and privacy

All data is in the user's own Firestore space and is protected by security rules. Slips are compressed to about 700 KB each, at most four per entry. A user can export the whole history as CSV and can delete the account and all data (password required).

## Known limits

- Slips are stored in Firestore, not Cloud Storage; revisit if photo volume grows.
- Invoice PDFs are plain text layouts; there is no logo or letterhead.
- Only email and password sign-in exists.
- There is no multi-user access to one business.
