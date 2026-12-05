# TasteHaven Restaurant Ordering & Billing System: Design

## Intent
A runnable Java Swing desktop app for an academic OOP project (IT1908). It must
work end to end (customer ordering, hidden staff login, menu management,
billing and receipts) and visibly demonstrate the 9 provided OOP modules.

## Goals
- Customers order without an account and get an `ORD-1001` style reference plus a timestamp.
- Staff login is hidden: `Ctrl+Shift+L` or double-clicking the customer footer.
- The Manager can add, edit, delete and toggle menu items. Changes show on the customer screen immediately.
- The Cashier can bill pending orders or walk-ins: discount (Senior/PWD 20% or custom %), VAT 12% and
  service charge 10% toggles, cash tendered and change, mark paid, receipt viewer and `.txt` export.
- Backend (`com.restaurant.backend.*`) has zero Swing/AWT imports.

## Non-goals / anti-goals
- No real database, networking or external libraries. No password hashing (mock data only).
- Anti-goal: OOP features bolted on where they don't fit. Every module tag must sit on code that does real work.

## Approaches considered
1. **Plain `javac` + in-memory singleton DB + listener callbacks (chosen).** No build tool needed and runs anywhere Java 21 is installed.
2. Maven/Gradle project. Rejected because it adds setup the brief explicitly avoids.
3. JavaFX. Rejected because the brief specifies Swing, and JavaFX is not bundled with the JDK.

## Decisions
- Module → code mapping lives in `README.md` and in `// [MODULE n]` comments.
- Services extend an abstract `ObservableService` (`addChangeListener(Runnable)`), so the UI refreshes on menu/order changes without the backend knowing Swing.
- `Cart` (live `MenuItem` refs) is separate from `Order` (immutable `OrderItem` snapshots). Both implement `Billable`.
- Billing order: subtotal → discount → service charge (on discounted amount) → VAT (on discounted + service) → total.
- Visual identity (revised again): minimalist local eatery. Charcoal #2A2724 primary, one mango accent #E9A83B for the main call to action (dark text on it), warm off-white #F7F6F3 background, charcoal #24211E staff header with a mango underline, leaf green #3E6B4B only for success (Available, Paid, change). All text pairs pass WCAG AA.

## Left to the builder
Exact spacing and component sizes, and wording of the helper text.
