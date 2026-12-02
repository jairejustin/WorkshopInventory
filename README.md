# Workshop Inventory

A console-based inventory manager for an electronics workshop, written in plain Java. It tracks microcontrollers, actuators, sensors and prototyping parts, with stock movements, low-stock warnings, sorting, reports, a transaction history and CSV persistence

---

## Table of Contents
1. [Features](#features)
2. [Screenshots](#screenshots)
3. [Project Structure](#project-structure)
4. [Class Diagram](#class-diagram)
5. [Build and Run](#build-and-run)
6. [Design Decisions](#design-decisions)
7. [Data File Format](#data-file-format)
8. [Testing](#testing)

---

## Features

| Menu | Feature | Notes |
|---|---|---|
| 1 | Add product | Pick a category, then enter the details. Duplicate IDs are rejected |
| 2 | View all products | Aligned table with a `LOW` flag and total value |
| 3 | Search by name | Partial and case-insensitive |
| 4 | Update product | Press Enter to keep a value. Quantity changes go through stock in / out |
| 5 | Delete product | Y/N confirmation. The array is compacted, no gaps |
| 6 | Stock in | Rejects amounts <= 0 and overflow |
| 7 | Stock out | Refuses more than available. Shows a low-stock warning with a suggested restock |
| 8 | Low stock list | Includes suggested reorder quantities |
| 9 | Sort | By name, price or quantity, ascending or descending |
| 10 | Inventory summary | Totals, count and value per category, low-stock list |
| 11 | Transaction history | Every add, update, delete, stock in and stock out is logged |
| 0 | Save and exit | Also saves automatically after every change |

**Persistence:** the inventory and its full transaction history are loaded at startup and saved after every change and on exit. On first run, `data/inventory.csv` is created from `data/sample_inventory.csv` (12 products, all four categories).

---

## Screenshots

**Main menu**

![Main menu](docs/menu.png)

**View all products (aligned table with LOW flag)**

![Product table](docs/view-all.png)

**Inventory summary**

![Summary report](docs/summary.png)

**Transaction history**

![History](docs/transaction.png)

---

## Project Structure

```
WorkshopInventory/
├── README.md
├── .gitignore
├── docs/ (contains images)
├── data/
│   ├── sample_inventory.csv (seed data)
│   └── inventory.csv (working save, created on first run)
└── src/
    ├── models/ (package `models`)
    │   ├── Product.java (abstract base class)
    │   ├── Microcontroller.java
    │   ├── Actuator.java
    │   ├── Sensor.java
    │   ├── PrototypingPart.java
    │   ├── StockTransaction.java
    │   └── classes.md (model contract)
    ├── logic/ (package `logic`)
    │   ├── Inventory.java
    │   ├── ProductFactory.java
    │   ├── InventoryStorage.java
    │   └── SampleData.java
    ├── ui/ (package `ui`)
    │   ├── InputHelper.java
    │   └── InventoryApp.java
    ├── Main.java (delegates to InventoryApp.main)
    └── AllTests.java
```

| Layer | Responsibility |
|---|---|
| `models` | Data and validation. Each class protects its own invariants |
| `logic` | Inventory operations, creation, file I/O. No console output |
| `ui` | All printing and input. Calls `logic`, never touches files directly |

---

## Class Diagram

![Class diagram](docs/diagram.png)

**Inheritance:** `Product` (abstract) is extended by `Microcontroller`, `Actuator`, `Sensor` and `PrototypingPart`. `Inventory` holds an array of `Product` and an array of `StockTransaction`. `ProductFactory` builds the right subclass from a category name.

---

## Build and Run

Requires a JDK (11 or newer) only.

```
cd src
javac Main.java
java Main

# tests
javac AllTests.java
java AllTests
```

Run from `src/` (or the repo root). The program looks for a `data/` folder in the current or parent directory.

---

## Design Decisions

- **IDs** are trimmed and stored uppercase, so `mcu-001` and `MCU-001` are the same product. An ID never changes after creation.
- **Unit price** may be 0 (donated parts, samples) but never negative, NaN or infinite.
- **Quantity** can never go below 0. It changes only through `addStock` / `removeStock`.
- **Fixed option sets** (wireless support, sensor interface) are validated case-insensitively and stored in canonical form.
- **Rejected calls never change the object.** Validation happens before assignment, and `Inventory.updateProduct` rolls back every field if any value is rejected.
- **Polymorphism instead of type checks.** `Product` exposes abstract methods (`getSpecialFieldLabel`, `getSpecialFieldValue`, `setSpecialFieldFromText`, `suggestRestockQuantity`) and optional extra-field hooks (`hasExtraField`, `getExtraFieldLabel`, ...). The UI and file code use these, so they never need `instanceof` or `getClass()`.
- **Factory.** `ProductFactory` is the single place that maps a category name to a subclass. `createPrototype` gives the UI a throwaway object to validate typed input against before the real product is created.
- **Recursion.** `Inventory.getTotalValue()` calls the recursive `sumValueFrom(index)`, which adds each product's value and recurses on the next index until the end of the array.
- **Arrays, not collections, in `Inventory`.** Products live in a fixed-capacity array (default 100). The history array doubles when full.
- **Atomic saves.** `InventoryStorage.save` writes to `inventory.csv.tmp` and then moves it over the real file, so a crash mid-save cannot corrupt the existing save.
- **Safe startup.** If the save file is corrupt, the app reports the line number and asks before starting empty. It never silently overwrites the file.

### Restock suggestions

| Category | Suggested quantity |
|---|---|
| Microcontroller | `reorderLevel + 5` |
| Actuator | `max(reorderLevel * 2, 10)` |
| Sensor | `reorderLevel + 10` |
| Prototyping Part | `50` |

---

## Data File Format

Plain CSV, one record per line, with a version header. Fields containing commas or quotes are quoted.

```
WORKSHOP_INVENTORY_V1
P,<category>,<id>,<name>,<unitPrice>,<quantity>,<reorderLevel>,<specialField>,<extraField>
T,<type>,<productId>,<quantity>,<sequence>,<timestamp>
```

`P` lines are products, `T` lines are transactions. Timestamps are kept on load and the sequence counter continues from the highest saved value.

---

## Testing

### Automated (`AllTests.java`)
Self-contained test runner. Covers:
- model validation and rejected values leaving objects unchanged
- stock movements, boundary cases (remove exactly the available amount)
- text parsing for every special and extra field (`"12V"`, `" 5 "`, `"40 pcs"`, `"i2c"`)
- `StockTransaction` validation
- `ProductFactory` creation
- `Inventory`: add, find, update, delete, stock in/out, search, sort (asc/desc), low stock, summary, history, full inventory
- `InventoryStorage`: save/load round trip, history and sequence restore, commas and quotes in names, missing file
- `SampleData`: seed file found, 8+ product

### Manual
- [x] letters, negatives, empty, whitespace, bad menu choice
- [x] duplicate ID
- [x] delete from empty / delete missing ID / non Y/N answer
- [x] stock out too big / exactly equal / triggers low stock
- [x] search with no results / mixed case / partial
- [x] sort empty inventory and one item
- [x] summary with an empty category
- [x] history after every kind of change
- [x] restart and confirm data and history persist
- [x] fresh clone, compile, run with only a JDK