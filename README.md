# STRUCTURE
```
WorkshopInventory/
├── README.md
├── .gitignore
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
    │   └── SampleData.java
    └── Main.java (for testing muna)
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
- [ ] Inventory holds one list of Product + transaction list (persistent by file, kahit csv file)
- [x] add product, reject duplicate ids, handle full if fixed array
- [x] find by id
- [ ] search by name (partial, case-insensitive)
- [x] update product
- [ ] delete product, no gaps/nulls
- [x] stock in
- [x] stock out, refuse if more than available
- [ ] low stock list + warning right after a stock out that triggers it
- [x] sort by name / price / quantity, asc + desc
- [ ] summary report (totals, count + value per category, low stock list)
- [x] every add/update/delete/stock in/stock out logs a transaction
- [ ] transaction history display
- [x] one recursive method we can explain // `sumValueFrom` method, sa Inventory.java
- [x] ProductFactory
- [ ] SampleData (8+ products, all categories)
- [x] Inventory prints nothing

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
- [x] public github repo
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