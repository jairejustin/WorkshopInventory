# Product
* **id:** Unique identifier.
* **name:** The name.
* **unitPrice:** Cost of a single unit or pack (non-negative).
* **quantity:** Current stock quantity.
* **reorderLevel:** What quantity prompts "low stock".

# Specialization of subclasses

## Actuator
* **operatingVoltage:** The electrical voltage required to safely run the motor/relay.

## Microcontroller
* **wirelessSupport:** Describes networking capabilities ("WiFi", "Bluetooth", "Both"d, "None").

## PrototypingPart
* **packSize:** The number of individual pieces inside one inventory unit ("40pcs Jumper Wires").

## Sensor
* **interfaceType:** The communication protocol used to connect to a board ("I2C", "SPI", "Analog").
