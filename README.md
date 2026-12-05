# TasteHaven: Restaurant Ordering and Billing System

A desktop app written in pure Java (Swing) for ordering and billing at a Filipino restaurant.
There is no database to install: all data lives in an in-memory mock database that is
reseeded every time the app starts.

![Customer ordering screen](docs/screenshots/2-customer-cart.png)

---

## 1. How to run

**Requirement:** JDK 17 or newer (built and tested on JDK 21). Check with `javac -version`.

**VS Code (recommended):** install the *Extension Pack for Java*, then **File → Open Folder…** and choose the
`TasteHaven` folder itself. Open `src/com/restaurant/Main.java` and press **F5**, or pick
**TasteHaven (app)** in *Run and Debug*. The project's `.vscode` settings already set the source folders,
UTF-8 and the working folder, so the dish photos in `images/` load.

**From a terminal** (run inside the `TasteHaven` folder):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```
```powershell
java -cp out com.restaurant.Main
```

**NetBeans / IntelliJ:** open the `TasteHaven` folder, mark `src` as the source root, set the encoding to UTF-8
and the working directory to the `TasteHaven` folder, then run `com.restaurant.Main`.

**Backend self-test** (47 checks, no JUnit needed): in VS Code, pick **TasteHaven (backend self-test)**.
From a terminal, compile `src` and `test` into `out`, then run `java -cp out com.restaurant.BackendSelfTest`.

## 2. Staff logins (hidden from customers)

The customer screen has **no visible login button**. To open the staff sign-in:

- press **Ctrl + Shift + L** anywhere in the window, or
- **double-click** the *TasteHaven* title or the footer text at the bottom.

| Role    | Username  | Password     | Opens                                            |
|---------|-----------|--------------|--------------------------------------------------|
| Manager | `manager` | `manager123` | Menu management (add, edit, delete, sold out)    |
| Cashier | `cashier` | `cashier123` | Orders and billing (discounts, VAT, cash, receipt) |

**Log out** (top right of the staff screens) returns to the customer screen.

## 3. What it does

| Screen | Features |
|---|---|
| **Customer** | Browse dishes by category or search, add/remove items, change quantities, see the live cart and subtotal, choose dine-in or take-out, and place an order. Placing an order gives a reference (`ORD-1001`, `ORD-1002`, …) and a timestamp. Sold-out dishes appear greyed out. If a dish in the cart is deleted or sold out, it is removed from the cart with a notice. |
| **Manager** | Table of every dish with a status badge; a form to add, edit, delete and toggle availability. Inputs are validated in the UI and again in `MenuService` (name required and unique, category required, price above ₱0 and at most ₱10,000). Changes appear on the customer screen immediately. |
| **Cashier** | Pending, paid and cancelled orders, plus **New walk-in order**. Billing offers no discount, Senior/PWD 20% (ID number required) or a custom %, plus toggles for VAT 12% and a 10% service charge. The total updates live. Enter the cash received (with Exact / ₱500 / ₱1,000 shortcuts) to see the change. **Charge** marks the order paid and opens the receipt. |
| **Receipt** | Aligned 40-column official receipt. It can be **saved as .txt** (UTF-8) or printed. |

How the bill is computed: subtotal − discount, then the service charge (on the discounted amount), then VAT (on the discounted amount + service charge), giving the total.

### Dish photos

Every dish card shows a real photo. The 13 seeded photos are freely licensed images from Wikimedia
Commons; the author and license of each one are listed in `images/CREDITS.txt`. Photos are read from the `images/` folder (see `images/README.txt` for the
file names the seeded menu expects, e.g. `images/pork-adobo.jpg`). If a photo is missing, the app draws an
illustrated picture for that dish instead (a plate, bowl or glass matching the category), so the menu never shows a
broken image. On the Manager screen, **Choose photo…** copies any JPG, PNG or GIF into `images/` and links
it to the dish. **Remove photo** goes back to the drawn picture.

## 4. How the 9 OOP modules are applied

Every place listed below is also marked in the source with a comment such as `// [MODULE 5 - Encapsulation]`.
Search the project for `MODULE 7` (for example) to jump to each example.

| # | Module (IT1908) | Where it is applied | What to look at |
|---|---|---|---|
| 1 | **Designing Methods** (access modifiers, optional specifiers, naming) | `Person.getFullName()` and `Discount.getLabel()` are `public final`; `Money` is a `final` class with a `private` constructor; `ObservableService` uses `protected` members; the panels use small `private` verb-named methods (`placeOrder`, `refreshMenu`, `buildHeader`) | Methods named as verbs; `public` / `protected` / `private` / package-private used on purpose |
| 2 | **Static Methods and Fields** | `Order.nextOrderNumber` (shared counter giving `ORD-1001…`), `MenuItem.nextNumber`, `BillingService.nextReceiptNumber`; `MockDatabase.getInstance()`; static utilities `Money.format()` and `MenuService.parsePrice()`; constants `VAT_RATE` and `SERVICE_CHARGE_RATE`; `UITheme` is all static | One shared copy for all objects; static methods called as `ClassName.method()` |
| 3 | **Method Overloading** | `Cart.add(MenuItem)` / `add(MenuItem, int)`; `BillingService.calculate(...)` with 1, 2 or 4 parameters; `AuthService.login(String, String)` / `login(String, char[])`; `MenuService.addItem(...)` with 3 or 4 parameters; `getItems()` / `getItems(Category)` / `getItems(Category, boolean)`; `Money.format(double)` / `format(double, boolean)` | Same name, different parameter lists |
| 4 | **Constructors** | Overloaded constructors chained with `this(...)`: `Order` (3 versions), `MenuItem`, `Manager`, `Cashier`, `PercentageDiscount`, `OrderItem`, `RoundedPanel`, `PillButton`, `CustomerOrderPanel`. `MockDatabase` has a `private` constructor | `this(...)` and `super(...)` as the first statement |
| 5 | **Encapsulation** (getters/setters, immutable classes) | `MenuItem`: private fields, `getPrice()`, `isAvailable()`, validating `setPrice()`. `User`: the password has no getter (only `checkPassword()`). **Immutable:** `Receipt`, `OrderItem` and `BillBreakdown` are `final` with `private final` fields and no setters. Lists are returned read-only (`Collections.unmodifiableList`) | `get`/`is`/`set` naming; immutability |
| 6 | **Inheritance** | `Manager` / `Cashier` → `User` → `Person` → `Object`; `SeniorPwdDiscount` → `PercentageDiscount` → `Discount`; `MenuService` / `OrderService` / `BillingService` → `ObservableService`; `ValidationException` → `RuntimeException`; the UI components extend `JButton`, `JLabel`, `JDialog` and `FlowLayout` | `extends`, `super(...)` in constructors, private fields not visible to subclasses |
| 7 | **Abstract Classes** | `Person` (abstract `getRoleTitle()`), `User` (abstract `canManageMenu()`, `canProcessPayments()`, `getWorkspaceName()`), `Discount` (abstract `computeDeduction()` plus concrete `describe()`), `ObservableService` | Abstract and concrete methods together; concrete subclasses must implement the abstract ones |
| 8 | **Interfaces** | `Billable` (constant `CURRENCY_SYMBOL`, abstract `getSubtotal()`, **default** `isEmpty()` and `getFormattedSubtotal()`), implemented by both `Cart` and `Order`. `Identifiable` (abstract `getId()`, **default** `hasId()`, **static** `formatId()`), implemented by `MenuItem`, `Order` and `User`. `ScrollableColumn` implements Swing's `Scrollable` | One class implementing several interfaces (`Order implements Billable, Identifiable`) |
| 9 | **Polymorphism** (overloading, overriding, casting) | **Dynamic:** `BillingService.calculate()` calls `discount.computeDeduction()` and the runtime type decides. `SeniorPwdDiscount.describe()` returns `super.describe() + " (ID)"`. **Upcasting:** `List<User>` holds a `Manager` and a `Cashier`; `Billable b = order`. **Downcasting:** `MainFrame.routeTo()` checks `user instanceof Manager` before `(Manager) user`. Overridden `toString()` and `paintComponent()` | Static (overloading, Module 3) and dynamic (overriding) polymorphism |

## 5. Project structure

```
TasteHaven/
├── .vscode/                               Run settings for VS Code (F5)
├── images/                                dish photos (missing ones are drawn automatically)
├── src/com/restaurant/
│   ├── Main.java                          entry point: mock DB → services → Swing window
│   ├── backend/                           NO Swing/AWT imports anywhere in here
│   │   ├── model/   Person, User, Manager, Cashier, Role,
│   │   │            MenuItem, Category, Cart, Order, OrderItem, OrderStatus, OrderType,
│   │   │            Discount, NoDiscount, PercentageDiscount, SeniorPwdDiscount,
│   │   │            BillBreakdown, Receipt, Billable, Identifiable, Money
│   │   ├── data/    MockDatabase          seeded staff, 13 dishes, 3 pending orders
│   │   └── service/ AuthService, MenuService, OrderService, BillingService,
│   │                ObservableService, ValidationException
│   └── frontend/
│       ├── theme/   UITheme, BrandMark, PillButton, ChipToggle, Badge, RoundedPanel,
│       │            HintTextField, ScrollableColumn, WrapLayout, DishImages, DishImageView
│       ├── dialog/  HiddenLoginDialog, OrderPlacedDialog, ReceiptDialog
│       └── ui/      MainFrame (CardLayout), CustomerOrderPanel, ManagerPanel, CashierPanel
├── test/com/restaurant/
│   ├── BackendSelfTest.java               47 checks on rules, numbering, bill math, export
│   └── UiSnapshot.java                    dev tool: renders each screen to PNG
└── docs/                                  design notes, plan, screenshots
```

**How the layers connect:** the UI calls only the services. The services read and write
`MockDatabase`. When data changes, a service runs the listeners the UI registered
(`addChangeListener(Runnable)`). That is how a menu edit appears on the customer screen
without the backend knowing anything about Swing.

## 6. Seeded menu

| Category | Dishes |
|---|---|
| Rice Meals | Classic Pork Adobo w/ Garlic Rice ₱165 · Chicken Inasal (Paa) w/ Java Rice ₱185 · Crispy Liempo w/ Atchara & Rice ₱210 · Beef Tapa w/ Sinangag & Egg ₱175 |
| Silog & Breakfast | Longsilog ₱135 · Bangsilog ₱145 |
| Noodles & Mains | Pancit Palabok ₱155 · Sinigang na Baboy ₱320 |
| Meryenda & Sides | Lumpiang Shanghai (8 pcs) ₱120 · Tokwa't Baboy ₱130 |
| Drinks & Desserts | Bottomless Iced Tea ₱65 · Calamansi Juice ₱55 · Halo-Halo Special ₱125 |

Sample pending orders: `ORD-1001` Juan dela Cruz, `ORD-1002` Maria Santos, `ORD-1003` Lola Nena.

## 7. Screenshots

| Manager | Cashier |
|---|---|
| ![Manager](docs/screenshots/4-manager.png) | ![Cashier](docs/screenshots/5-cashier.png) |

| Order placed | Staff sign-in | Receipt |
|---|---|---|
| ![Order placed](docs/screenshots/7-order-placed.png) | ![Login](docs/screenshots/3-login.png) | ![Receipt](docs/screenshots/6-receipt.png) |
