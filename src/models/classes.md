# Model classes

All model errors are `IllegalArgumentException` with a readable message. A rejected call never changes the object.

# Product (abstract)

## Fields
* **id:** Unique identifier. Trimmed and stored UPPERCASE (case-insensitive). Never changes after creation.
* **name:** The name (not blank).
* **unitPrice:** Cost of a single unit or pack. 0 is allowed; negative, NaN, infinite are rejected.
* **quantity:** Current stock quantity (never below 0).
* **reorderLevel:** Quantity at or below which the product counts as "low stock" (not negative).

## Behaviors
| Method | What it does |
|---|---|
| `getId()`, `getName()`, `getUnitPrice()`, `getQuantity()`, `getReorderLevel()` | Getters |
| `setName`, `setUnitPrice`, `setQuantity`, `setReorderLevel` | Validated setters (`final`, since the constructor calls them) |
| `addStock(int)` | Adds to quantity. Rejects amount <= 0 or overflow |
| `removeStock(int)` | Subtracts from quantity. Rejects amount <= 0 or more than available (exactly equal is OK, leaves 0) |
| `getInventoryValue()` | `unitPrice * quantity` |
| `isLowStock()` | `quantity <= reorderLevel` |
| `getCategory()` *(abstract)* | Category name, used for grouping in tables and the summary |
| `getSpecialFieldLabel()` *(abstract)* | Label of the category-specific field, for display |
| `getSpecialFieldValue()` *(abstract)* | Value of the category-specific field, for display |
| `setSpecialFieldFromText(String)` *(abstract)* | Parses typed text into the category-specific field (used by the update flow) |
| `suggestRestockQuantity()` *(abstract)* | Suggested reorder amount |
| `hasExtraField()` | Returns `false` by default |
| `getExtraFieldLabel()` | Returns `null` by default |
| `getExtraFieldValue()` | Returns `null` by default |
| `setExtraFieldFromText(String)` | Does nothing by default |

# Subclasses

## Microcontroller

### Fields
* **wirelessSupport (special field):** Fixed set: `WiFi`, `Bluetooth`, `Both`, `None`. Case-insensitive input, stored in canonical form.
* **operatingVoltage:** Supply voltage of the board. Finite number > 0. A plain extra field, not the special field, so it is not part of `getSpecialFieldValue()` / `setSpecialFieldFromText()`.

### Behaviors
| Method | What it does |
|---|---|
| `getWirelessSupport()` / `setWirelessSupport(String)` | Get / set, validated against the fixed set |
| `getOperatingVoltage()` / `setOperatingVoltage(double)` | Get / set, must be finite and > 0 |
| `Microcontroller.getAllowedWirelessOptions()` | Static. The allowed options, for building a menu |
| `getSpecialFieldLabel()` | `"wireless"` |
| `getSpecialFieldValue()` | The wireless support, e.g. `"WiFi"` |
| `setSpecialFieldFromText(String)` | Same as `setWirelessSupport` |
| `suggestRestockQuantity()` | `reorderLevel + 5` |
| `hasExtraField()` | Returns `true` |
| `getExtraFieldLabel()` | `"voltage"` |
| `getExtraFieldValue()` | e.g. `"5.0V"` |
| `setExtraFieldFromText(String)` | Parses text (e.g., `"5"`, `"3.3V"`) and sets voltage |

## Actuator

### Fields
* **operatingVoltage (special field):** Voltage needed to run the motor/relay. Finite number > 0.

### Behaviors
| Method | What it does |
|---|---|
| `getOperatingVoltage()` / `setOperatingVoltage(double)` | Get / set, must be finite and > 0 |
| `getSpecialFieldLabel()` | `"voltage"` |
| `getSpecialFieldValue()` | e.g. `"5.0V"` |
| `setSpecialFieldFromText(String)` | Accepts `"5"`, `"3.3"`, `"12V"` |
| `suggestRestockQuantity()` | `max(reorderLevel * 2, 10)`, so a reorder level of 0 doesn't suggest 0 |

## Sensor

### Fields
* **interfaceType (special field):** Fixed set: `I2C`, `SPI`, `UART`, `Analog`, `Digital`. Case-insensitive input, stored in canonical form.

### Behaviors
| Method | What it does |
|---|---|
| `getInterfaceType()` / `setInterfaceType(String)` | Get / set, validated against the fixed set |
| `Sensor.getAllowedInterfaceOptions()` | Static. The allowed options, for building a menu |
| `getSpecialFieldLabel()` | `"interface"` |
| `getSpecialFieldValue()` | The interface type, e.g. `"I2C"` |
| `setSpecialFieldFromText(String)` | Same as `setInterfaceType` |
| `suggestRestockQuantity()` | `reorderLevel + 10` |

## PrototypingPart

### Fields
* **packSize (special field):** Number of pieces in one inventory unit (>= 1).

### Behaviors
| Method | What it does |
|---|---|
| `getPackSize()` / `setPackSize(int)` | Get / set, must be >= 1 |
| `getSpecialFieldLabel()` | `"pack size"` |
| `getSpecialFieldValue()` | e.g. `"40 pcs"` |
| `setSpecialFieldFromText(String)` | Accepts `"40"` or `"40 pcs"` |
| `suggestRestockQuantity()` | Always `50` |

# StockTransaction

Immutable record of one change. Getters only.

## Fields
* **type:** `ADD`, `UPDATE`, `DELETE`, `STOCK_IN`, `STOCK_OUT` (enum `StockTransaction.Type`)
* **productId:** ID of the product affected (not blank)
* **quantity:** Amount moved for STOCK_IN / STOCK_OUT. Use 0 for ADD / UPDATE / DELETE (not negative)
* **sequence:** Order number, assigned by `Inventory`
* **timestamp:** Set automatically when the transaction is created

## Behaviors
| Method | What it does |
|---|---|
| `new StockTransaction(type, productId, quantity, sequence)` | Validates and creates the record, timestamp = now |
| `new StockTransaction(type, productId, quantity, sequence, timestamp)` | Same, but keeps a given timestamp (used when loading a saved file) |
| `getType()`, `getProductId()`, `getQuantity()`, `getSequence()`, `getTimestamp()` | Getters |
| `toString()` | One-line text for the history display |
