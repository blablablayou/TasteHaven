# TasteHaven Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans. Steps use checkbox syntax.

**Goal:** Build the TasteHaven Swing app described in the spec.
**Architecture:** Backend models, mock DB and services with no UI imports. The Swing frontend talks only to services.
**Tech Stack:** Java 21, Swing, plain `javac`.
**Spec:** `docs/superpowers/specs/2026-12-06-tastehaven-design.md`

## Global Constraints
- Packages exactly as in the brief, under `src/com/restaurant/`.
- Currency `₱` (written as `₱` in source). Order refs start at `ORD-1001`.
- Seed menu: 13 items with the exact prices from the brief.
- Logins: `manager` / `manager123`, `cashier` / `cashier123`.

## Review Focus
- Non-numeric, zero or negative price typed by the manager → a clear warning, and nothing is saved.
- Placing an empty cart, or a cart holding an item that just went sold out → rejected with the item named.
- Cash tendered below the total → refused, and the order stays pending.
- An order that is already paid or cancelled → cannot be charged again.
- A deleted or sold-out item still in a customer's cart → removed from the cart, with a notice.

### Task 1: Backend model, mock data, services
Files: `backend/model/*`, `backend/data/MockDatabase.java`, `backend/service/*`.
- [ ] Write `test/com/restaurant/BackendSelfTest.java` covering the seed prices, ORD-1001 numbering, the bill math
      (₱330 + Senior 20% + VAT + service), price validation, the insufficient-cash refusal and the double-charge refusal.
- [ ] Implement until `java -cp out com.restaurant.BackendSelfTest` prints `ALL PASSED`.

### Task 2: Frontend
Files: `frontend/theme/*`, `frontend/dialog/*`, `frontend/ui/*`, `Main.java`.
- [ ] Build the customer, manager and cashier views, the login dialog and the receipt dialog.
- [ ] Compile cleanly. Launch, screenshot each view, and walk the order → bill → receipt flow.

### Task 3: README
- [ ] Run instructions, credentials, the 9-module mapping table and the folder tree.
