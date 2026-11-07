```
WorkshopInventory/
├── README.md
├── .gitignore
└── src/
    ├── model/
    │   ├── Product.java (abstract class)
    │   ├── Microcontroller.java
    │   ├── Actuator.java
    │   ├── Sensor.java
    │   ├── PrototypingPart.java
    │   └── StockTransaction.java
    ├── logic/
    │   ├── Inventory.java
    │   ├── ProductFactory.java
    │   └── SampleData.java
    └── Main.java
```

# Checklist

## Rules
- JDK only, no external libs
- no instanceof / getClass() / category checks in logic or ui
- all fields private, bad values rejected, stock never below 0
- main branch always compiles
- Github repo must be public
- Fresh clone from github repo must compile with no setup beyond JDK
- only submit code you can explain

## Status
- [x] Product abstract class + validation (models done mostly)
- [x] 4 subclasses (Microcontroller, Actuator, Sensor, PrototypingPart)
- [x] Main.java is just a temp manual test, not the real launcher
- [ ] heads up: one more abstract method coming (update special field from a String), existing names stay the same

## Models fixes
- [ ] add abstract method to set special field from text, implement in all 4 subclasses
- [ ] Actuator voltage accepts NaN, add isNaN/isInfinite check
- [ ] Actuator restock returns 0 if reorder level is 0
- [ ] Actuator handling note is still "IDK"
- [ ] Microcontroller label says "wifi mode", rename it
- [ ] make setters called in Product constructor final
- [ ] decide: price 0 ok? IDs case-sensitive? wireless free text or fixed set?
- [ ] Main prints PASSED without checking values, fix it
- [ ] typo in fields.md ("Both"d)
- [ ] update ModelTests to match models package + method names

## StockTransaction + Inventory
- [ ] StockTransaction (type, product id, qty, timestamp/sequence, getters only)
- [ ] Inventory holds one list of Product + transaction list
- [ ] add product, reject duplicate ids, handle full if fixed array
- [ ] find by id
- [ ] search by name (partial, case-insensitive)
- [ ] update product
- [ ] delete product, no gaps/nulls
- [ ] stock in
- [ ] stock out, refuse if more than available
- [ ] low stock list + warning right after a stock out that triggers it
- [ ] sort by name / price / quantity, asc + desc
- [ ] summary report (totals, count + value per category, low stock list)
- [ ] every add/update/delete/stock in/stock out logs a transaction
- [ ] transaction history display
- [ ] one recursive method we can explain
- [ ] ProductFactory
- [ ] SampleData (8+ products, all categories)
- [ ] Inventory prints nothing

## Console UI
- [ ] InputHelper (safe int / double / text, retry on bad input)
- [ ] InventoryApp menu with do-while + switch
- [ ] add product flow (pick category then details)
- [ ] view all in aligned table
- [ ] search, update, delete with Y/N, stock in/out
- [ ] low stock, sort, summary, history
- [ ] bad input = error + retry, never crash
- [ ] InventoryApp has its own main

## Testing
- [ ] letters, negatives, empty, whitespace, bad menu choice
- [ ] duplicate id
- [ ] full inventory (if fixed array)
- [ ] delete from empty / delete missing id / non Y/N answer
- [ ] stock out too big / exactly equal / triggers low stock
- [ ] search no results / mixed case / partial
- [ ] sort empty + one item
- [ ] summary with empty category
- [ ] history after every kind of change
- [ ] fresh clone, compile, run with only a JDK

## Deliverables
- [ ] public github repo
- [ ] GroupName_Documentation.pdf (repo link visible + contribution statement)
- [ ] GroupName_ClassDiagram.png/pdf
- [ ] GroupName_Presentation.pdf/pptx

## Bonus
- [ ] file persistence (+6)
- [ ] custom exceptions (+3)
- [ ] interfaces (+3)
- [ ] undo last transaction (+4)
- [ ] report export (+3)
- [ ] advanced search/filters (+3)
