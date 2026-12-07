package com.infiniteloopers.outpostmeridian.model;

public class InventoryItem {

    private int id;
    private int inventoryId;
    private int slotNumber;
    private int quantity;
    private Item item;

    public InventoryItem(int id, int inventoryId, int slotNumber, int quantity, Item item) {
        validateQuantity(quantity);
        this.id = id;
        this.inventoryId = inventoryId;
        this.slotNumber = slotNumber;
        this.quantity = quantity;
        this.item = item;
    }

    public int getId() {
        return id;
    }

    public int getInventoryId() {
        return inventoryId;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public Item getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        validateQuantity(quantity);
        this.quantity = quantity;
    }

    private void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > item.getMaxStack()) {
            throw new IllegalArgumentException(
                    "quantity must be between 1 and " + item.getMaxStack());
        }
    }

}