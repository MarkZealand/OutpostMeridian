package com.infiniteloopers.outpostmeridian.service;

import com.infiniteloopers.outpostmeridian.model.Inventory;
import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Item;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.repository.DbInventoryItemRepository;
import com.infiniteloopers.outpostmeridian.repository.DbInventoryRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class InventoryService {

    private final DbInventoryRepository dbInventoryRepository;
    private final DbInventoryItemRepository dbInventoryItemRepository;

    public InventoryService(DbInventoryRepository dbInventoryRepository,
                            DbInventoryItemRepository dbInventoryItemRepository) {
        this.dbInventoryRepository = dbInventoryRepository;
        this.dbInventoryItemRepository = dbInventoryItemRepository;
    }

    public void addItemToInventory(Inventory inventory, Item item) throws SQLException {
        //Find eksisterende stack (null hvis ingen)
        InventoryItem existingStack = findExistingStack(inventory, item);

        //Validér slots
        int newRows = existingStack == null ? 1 : 0;
        int availableSlots = Math.min(inventory.getUnlockedSlots(), inventory.getMaxSlots());
        if (inventory.getItems().size() + newRows > availableSlots) {
            throw new IllegalArgumentException("Not enough slots");
        }

        //Validér vægt
        if (inventory.totalWeight() + item.getWeightKg() > inventory.getMaxWeightKg()) {
            throw new IllegalArgumentException("Too heavy");
        }

        //Fyld op i stack eller opret ny
        if (existingStack != null) {
            int newQuantity = existingStack.getQuantity() + 1;
            dbInventoryItemRepository.updateQuantity(existingStack.getId(), newQuantity);
            existingStack.setQuantity(newQuantity);
        }
        else {
            int slotNumber = nextAvailableSlot(inventory);
            InventoryItem newItem = new InventoryItem(0, inventory.getId(), slotNumber, 1, item);
            int id = dbInventoryItemRepository.saveAndReturnId(newItem);
            inventory.getItems().add(new InventoryItem(id, inventory.getId(), slotNumber, 1, item));
        }
    }

    private int nextAvailableSlot(Inventory inventory) {
        //Selvom vi bruger ArrayList til at håndtere inventoryItems i koden, bruger vores Database jo indekserede slots.
        //Derfor kan der eksempelvis være plads på slot 3, selvom der er 12 items osv.
        //Det kræver altså, at vi itererer gennem vores Inventory slots for at finde det første ledige slot.
        List<Integer> slotsInUse = new ArrayList<>();
        for (InventoryItem item : inventory.getItems()) {
            slotsInUse.add(item.getSlotNumber());
        }
        for (int slot = 1; slot <= Math.min(inventory.getUnlockedSlots(), inventory.getMaxSlots()); slot++) {
            if (!slotsInUse.contains(slot)) {
                return slot;
            }
        }
        throw new IllegalStateException("No unlocked inventory slots are available");
    }

    //Hjælpemetode der checker om vi allerede har et stackable InventoryItem, og hvis så, returnerer det.
    private InventoryItem findExistingStack(Inventory inventory, Item item) {
        if (item.getMaxStack() <= 1) {
            return null;
        }
        for (InventoryItem inventoryItem : inventory.getItems()) {
            if (inventoryItem.getItem().getId() == item.getId()
                    && inventoryItem.getQuantity() < item.getMaxStack()) {
                return inventoryItem;
            }
        }
        return null;
    }

    public void removeItemFromInventory(Player player, InventoryItem item) throws SQLException {
        //Først tjekker vi om item er equipped. Altså, vi kan godt slette et item fra inventory hvis det er equipped i princippet,
        //men det er lidt simplere at nægte, da vi så ikke også skal fjerne item fra equipment listen hvis det er, og vi skal alligevel
        //lave et tjek om it item er equipped uanset om vi sletter equipped items eller ej. Så dette føles mere elegant.

        if (player.getEquipment().isEquipped(item)) {
            throw new IllegalStateException(
                    "Cannot remove equipped item – unequip it first");
        }

        //Vi har allerede det specifikke InventoryItem sendt til os i metoden, så vi behøver ikke slå det op og kan direkte manipulere det.
        if (item.getQuantity() > 1) {
            int newQuantity = item.getQuantity() - 1;
            dbInventoryItemRepository.updateQuantity(item.getId(), newQuantity);
            item.setQuantity(newQuantity);
        } else {
            dbInventoryItemRepository.delete(item.getId());
            player.getInventory().getItems().remove(item);
        }
    }

    public void unlockSlots(Player player, int amount) throws SQLException {

        if (!canUnlockSlots(player, amount)) {
            throw new IllegalStateException("Cannot unlock slots");
        }
        else {
            Inventory inventory = player.getInventory();
            int costToUnlock = amount * inventory.getSlotUnlockCost();
            int newCredits = player.getCredits() - costToUnlock;
            int newUnlockedSlots = inventory.getUnlockedSlots() + amount;

            dbInventoryRepository.updateUnlockState(
                    player.getId(), newCredits, inventory.getId(), newUnlockedSlots);
            player.setCredits(newCredits);
            inventory.setUnlockedSlots(newUnlockedSlots);
        }
    }

    public boolean canUnlockSlots(Player player, int amount) {
        if(amount <= 0)
            return false;
        if(player.getInventory().getUnlockedSlots() + amount <= player.getInventory().getMaxSlots()) {
            if(player.getCredits() >= amount * player.getInventory().getSlotUnlockCost()) {
                return true;
            }
        }
        return false;
    }
}