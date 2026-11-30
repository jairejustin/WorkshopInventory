# STRUCTURE
```
WorkshopInventory/
├── README.md
├── .gitignore
├── data/
│   ├── sample_inventory.csv   (seed data)
│   └── inventory.csv          (working save)
└── src/
    ├── models/   (package `models`)
    │   ├── Product.java (abstract class)
    │   ├── Microcontroller.java
    │   ├── Actuator.java
    │   ├── Sensor.java
    │   ├── PrototypingPart.java
    │   ├── StockTransaction.java
    │   └── classes.md
    ├── logic/
    │   ├── Inventory.java
    │   ├── ProductFactory.java
    │   ├── InventoryStorage.java
    │   └── SampleData.java
    ├── ui/ 
    │   ├── InputHelper.java
    │   └── InventoryApp.java 
    ├── Main.java
    └── AllTests.java

```
# Build and Run:
```
cd src
javac Main.java
java Main.java

// the tests
javac AllTests.java
java AllTests.java
```

# Checklist:

## Rules (from final project document)
- JDK only, no external libs
- no instanceof / getClass() / category checks in logic or ui
- all fields private, bad values rejected, stock never below 0
- main branch always compiles
- Github repo must be public
- Fresh clone from github repo must compile with no setup beyond JDK
- only submit code you can explain

## Models
- [x] Product (abstract): id, name, unitPrice, quantity, reorderLevel, with validation
- [x] Product shared behaviour: inventory value, low stock check, `addStock` / `removeStock`
- [x] Microcontroller: wireless support (fixed set) + operating voltage
- [x] Actuator: operating voltage
- [x] Sensor: interface type (fixed set)
- [x] PrototypingPart: pack size
- [x] Category-specific restock suggestion in all 4 subclasses
- [x] Set special field from text (`setSpecialFieldFromText`) in all 4 subclasses
- [x] StockTransaction: type, product id, quantity, sequence, timestamp, getters only
- [x] All fields private, bad values rejected, stock never below 0
- [x] Design decisions made (see Model contract): price 0 allowed, IDs case-insensitive, fixed option sets
- [x] Main.java: temp model test with real checks

## Inventory
- [x] Inventory holds one array of Product + transaction array (in memory)
- [x] persistence by file (csv) // `InventoryStorage.save` / `load`, `SampleData.loadOrSeed()`
- [x] add product, reject duplicate ids, handle full if fixed array
- [x] find by id
- [x] search by name (partial, case-insensitive)
- [x] update product
- [x] delete product, no gaps/nulls
- [x] stock in
- [x] stock out, refuse if more than available
- [x] low stock list + stockOut returns low-stock flag (warning display is in Console UI)
- [x] sort by name / price / quantity, asc + desc
- [x] summary report (totals, count + value per category, low stock list)
- [x] every add/update/delete/stock in/stock out logs a transaction
- [x] transaction history display // `Inventory.getHistoryReport()`, UI just prints it
- [x] one recursive method we can explain // `sumValueFrom` method, sa Inventory.java
- [x] ProductFactory
- [x] SampleData (8+ products, all categories) // data/sample_inventory.csv (12 products); `SampleData.loadOrSeed()` creates data/inventory.csv from it on first run, loads it after that
- [x] Inventory prints nothing

## Console UI
- [x] InputHelper (safe int / double / text, retry on bad input)
- [x] InventoryApp menu with do-while + switch
- [x] add product flow (pick category then details)
- [x] view all in aligned table
- [x] search, update, delete with Y/N, stock in/out
- [x] low stock, sort, summary, history
- [x] show low-stock warning right after a stock out that triggers it
- [x] bad input = error + retry, never crash
- [x] InventoryApp has its own main

## Manual Testing
- [x] letters, negatives, empty, whitespace, bad menu choice
- [x] duplicate id
- [x] delete from empty / delete missing id / non Y/N answer
- [x] stock out too big / exactly equal / triggers low stock
- [x] search no results / mixed case / partial
- [x] sort empty + one item
- [x] summary with empty category
- [x] history after every kind of change
- [x] fresh clone, compile, run with only a JDK

## Deliverables
- [x] public github repo
- [ ] GroupName_Documentation.pdf (repo link visible + contribution statement)
- [ ] GroupName_ClassDiagram.png/pdf
- [ ] GroupName_Presentation.pdf/pptx

## Bonus
- [ ] file persistence (+6) // InventoryStorage done; still needs load on start / save on exit in InventoryApp
- [ ] custom exceptions (+3)
- [ ] interfaces (+3)
- [ ] undo last transaction (+4)
- [ ] report export (+3)
- [ ] advanced search/filters (+3)
