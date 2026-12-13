# Wood Yard — product and mobile experience plan

## Product goal

Wood Yard is a mobile-first operating and accounting system for a timber yard that buys raw wood by weight, processes it into saleable categories, sells finished stock, pays workers, and manages customer/supplier balances.

The product must be simple enough for daily counter use, while keeping inventory, costing and accounting accurate behind the scenes.

## Core business lifecycle

1. Buy raw wood from a supplier.
2. Receive and identify the raw stock lot.
3. Cut/process raw stock into finished categories and saleable by-products.
4. Track finished stock by category and measurement unit.
5. Sell categories to customers with partial/full payments.
6. Pay workers and record production costs.
7. Reconcile cash, bank, receivables, payables and expenses.
8. Issue verifiable digital documents and business reports.

## Measurement rules

### Mass

- Default local convention: 1 Munn = 40 kg.
- Accept Munn, kg, decimal Munn, and mixed quantities such as 40 Munn + 30 kg.
- Normalize mass to kilograms for calculations and storage.
- Preserve the original quantity representation and rate basis for audit and display.
- Examples:
  - 40 Munn + 30 kg = 1,630 kg = 40.75 Munn.
  - 40.25 Munn = 1,610 kg.
- Support rates per Munn and per kg. Equivalent rates must produce equivalent totals.
- The Munn-to-kg factor must be a business setting, not an unchangeable assumption.

### Volume and pieces

- CFT is volume, not mass. Never infer a universal kg-to-CFT conversion.
- Sawn wood CFT comes from measured dimensions and piece count.
- Round-log measurement methods must be explicit (for example Hoppus) and visible on the purchase/measurement record.
- Each category defines its own stock and sale unit: CFT, Munn, kg, pieces, or another configured unit.
- Store the actual measurement and method used, not just a rounded display value.

## Main modules

### Dashboard
- Cash and bank balances.
- Today's sales, purchases, expenses and collections.
- Receivables and payables.
- Raw and finished stock alerts.
- Quick actions: sale, purchase, cutting, receive, pay, expense.
- Recent activity and items needing attention.

### Purchases / raw wood
- Supplier and supplier ledger.
- Wood type, grade, source and purchase lot.
- Quantity entry in Munn, kg, decimal Munn or mixed Munn + kg.
- Rate per Munn or kg.
- Optional gross, tare, deduction and net-weight details.
- Vehicle, loading, unloading, transport and other direct costs.
- Supplier advance, amount paid now and outstanding balance.
- Purchase voucher, attachment/photo and document history.
- A purchase increases raw stock only after confirmation.

### Processing / cutting batches
- Select one or more raw stock lots.
- Record the quantity consumed in its original unit.
- Record multiple output categories with their own units and measured quantities.
- Record sawdust, offcuts and other saleable by-products separately.
- Record actual scrap/wastage and explain differences.
- Attach workers, labour cost, machine/fuel cost and other direct processing costs.
- Allocate batch cost to outputs using a configured costing method (recommended initial default: relative expected sales value, with manual review/override).
- Do not compare kg input directly with CFT output or invent a conversion factor.
- A confirmed batch atomically consumes raw stock and creates finished/by-product stock.

### Inventory
- Separate raw stock from finished stock and by-products.
- Stock lots retain purchase source, rate, date and remaining quantity.
- Finished stock retains its processing batch and allocated cost.
- Support stock count, damage, adjustment, return and transfer records.
- Low-stock thresholds are configurable per category.
- Never silently allow negative stock.

### Sales and invoices
- Customer, category, quantity, rate and line-level discount.
- Configurable retail/wholesale rates and authorized manual price override.
- Optional transport/loading, tax/other charges and overall discount.
- Full, partial and credit sales.
- Record payment method, account, reference and due date.
- Sales invoice, receipt, return and credit note.
- Confirmed sale decreases finished stock and posts customer/cash ledger entries together.
- Invoice is an immutable snapshot of the transaction at issue time.

### Parties and ledgers
- One party record can have customer, supplier and worker roles.
- Keep customer receivables and supplier payables as distinct sub-ledgers unless an explicitly authorized settlement is recorded.
- Show opening balance, invoices, purchases, receipts, payments, advances, returns and adjustments.
- Party statement can be shared as a document.

### Labour
- Worker profile and contact number.
- Wage methods: daily, per piece, per CFT, per Munn/kg, per batch or fixed job.
- Link wages to cutting batches where applicable.
- Advances, deductions, earned wages, paid amount and outstanding balance.
- Payment voucher / worker receipt with its own verification link.
- Worker payment must update the worker ledger and selected cash/bank account.

### Expenses
- Categories: transport, loading/unloading, fuel, electricity, rent, repairs, blades/tools, wages and other.
- Distinguish direct production costs (allocated to stock/batches) from operating expenses.
- Vendor, amount, date, payment account, note and optional attachment.
- Avoid counting a direct cost twice in both stock cost and operating expenses.

### Accounts and reports
- Cash drawers and bank accounts.
- Receipts, payments, transfers and daily cash closing.
- Daily/monthly sales and purchases.
- Gross profit and net profit.
- Category-wise sales, margin and profitability.
- Raw/finished stock valuation.
- Cutting output, by-products, wastage and labour cost.
- Customer receivable and supplier payable ageing.
- Export/share statements and reports.

## Document delivery and online verification

Document types include sales invoices, payment receipts, purchase vouchers, supplier payment vouchers, labour payment receipts, expense vouchers, returns and credit notes.

- Each issued document receives a unique number and an unpredictable verification token.
- QR code opens a public HTTPS verification page.
- Verification checks the server record and reports valid, cancelled, reversed or not found.
- Show only minimum public information: issuing business, document number/type, date, amount and payment status. Do not expose private phone numbers, addresses or full ledger history.
- A QR containing only a sequential invoice number is not secure.
- A document is not shown as verified while the device is offline or the server cannot confirm it.
- After the transaction is committed, enqueue WhatsApp delivery through a server-side outbox. The message contains the document link and/or PDF.
- Delivery status is separate from transaction status: queued, sent, delivered or failed.
- A failed message must never undo a saved invoice or payment. Allow safe retry and manual share.
- Respect customer/worker communication consent and the provider's approved messaging rules.

## Accounting and data-integrity rules

- Every posted business action creates linked inventory movements, party-ledger entries and balanced journal entries as applicable.
- Use a single transaction boundary for sale + stock decrement + customer balance + cash/bank posting.
- Use the same principle for purchase, cutting, labour payment, expense, return and stock adjustment.
- Posted documents are not silently edited. Correct them with a reversal, return or credit note.
- Every record stores who created/confirmed it, when, and its source device/session.
- Support role permissions for owner, manager, cashier, stockkeeper and accountant.
- Maintain backups, access control and an audit trail.
- If offline entry is supported, clearly mark pending sync; never claim an invoice is online-verified or WhatsApp-sent before server confirmation.

## Mobile navigation

Use four stable bottom destinations:
- Home — overview and quick actions.
- Sales — sales, purchases, expenses, payments and invoices.
- Khata — customers, suppliers, workers and statements.
- More — stock, cutting, labour, categories, accounts, reports and settings.

Keep the central add action for frequent entries. Use full-screen forms for multi-step purchases, cutting and sales; use bottom sheets for short actions such as selecting a party, adding a payment method or choosing a category.

## Visual design principles

- Continue the existing Wood Yard light theme: warm neutral canvas, forest-green primary, white surfaces, charcoal text and restrained pastel accents.
- Reuse the existing theme tokens, cards, fields, buttons, headers, bottom sheets, sticky footers and typed form owner.
- Mobile-first, readable numeric hierarchy and clear unit labels.
- Avoid dense tables; use compact, scannable transaction and party cards.
- Show calculations beside the fields that affect them.
- Keep the primary action visible above system navigation and keyboard.
- Maintain 48dp minimum touch targets, accessible labels, RTL compatibility and scalable text.
- Distinguish sample/prototype data from confirmed business records.

## Delivery phases

### Phase 1 — reliable daily operations
- Weight-based purchase entry and supplier balances.
- Raw stock lots and finished stock categories.
- Cutting batches, output, by-products, labour and wastage.
- Sales, partial payments, customer ledgers and invoice previews.
- Labour payments and expense recording.

### Phase 2 — production accounting and documents
- Server-backed transaction posting and stock ledger.
- Cost allocation and category-level profitability.
- PDF/print templates, invoice QR and public verification.
- WhatsApp delivery queue and delivery status.
- Customer/supplier/worker statements.

### Phase 3 — business control
- Cash/bank reconciliation and day closing.
- Advanced reports, ageing and exports.
- Roles/permissions, audit review and multi-device sync.
- Offline pending-entry support with safe conflict handling.

## Current implementation boundary

The Android repository is currently a UI prototype. New screens and sample calculations must remain explicitly preview-only until a real backend/local persistence contract is implemented. Do not add fake API calls, fake delivery confirmations or fake online verification.
