package com.infiniteloopers.outpostmeridian.service;

import com.infiniteloopers.outpostmeridian.model.Inventory;
import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Item;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.exception.InventoryWeightLimitException;
import com.infiniteloopers.outpostmeridian.repository.InventoryItemRepository;
import com.infiniteloopers.outpostmeridian.repository.DbInventoryRepository;
import com.infiniteloopers.outpostmeridian.repository.DbPlayerRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


//InventoryService håndterer regler for inventory, såsom vægtgrænse, slots og stakke.
//Den gemmer ændringer gennem repositories og opdaterer de relevante objekter i memory.
public class InventoryService {

    private final DbInventoryRepository dbInventoryRepository;
    private final DbPlayerRepository dbPlayerRepository;
    private final InventoryItemRepository inventoryItemRepository;

    public InventoryService(DbInventoryRepository dbInventoryRepository,
                            DbPlayerRepository dbPlayerRepository,
                            InventoryItemRepository inventoryItemRepository) {
        this.dbInventoryRepository = dbInventoryRepository;
        this.dbPlayerRepository = dbPlayerRepository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    public void addItemToInventory(Inventory inventory, Item item)
            throws SQLException, InventoryWeightLimitException {
        //Find eksisterende stack (null hvis ingen)
        InventoryItem existingStack = findExistingStack(inventory, item);

        //Validér slots
        int newRows = 0;
        if (existingStack == null) {
            newRows = 1;
        }
        int availableSlots = Math.min(inventory.getUnlockedSlots(), inventory.getMaxSlots());
        if (inventory.getItems().size() + newRows > availableSlots) {
            throw new IllegalArgumentException("There are no free inventory slots.");
        }

        //Validér vægt
        if (inventory.totalWeight() + item.getWeightKg() > inventory.getMaxWeightKg()) {
            throw new InventoryWeightLimitException(
                    "This item would exceed the inventory's weight limit.");
        }

        //Fyld op i stack eller opret ny
        if (existingStack != null) {
            int newQuantity = existingStack.getQuantity() + 1;
            inventoryItemRepository.updateQuantity(existingStack.getId(), newQuantity);
            existingStack.setQuantity(newQuantity);
        }
        else {
            int slotNumber = nextAvailableSlot(inventory);
            InventoryItem newItem = new InventoryItem(0, inventory.getId(), slotNumber, 1, item);
            int id = inventoryItemRepository.saveAndReturnId(newItem);
            inventory.getItems().add(new InventoryItem(id, inventory.getId(), slotNumber, 1, item));
        }
    }

    private int nextAvailableSlot(Inventory inventory) {
        //Selvom vi bruger ArrayList til at håndtere inventoryItems i koden, bruger vores Database jo indekserede slots.
        //Derfor kan der eksempelvis være plads på slot 3, selvom der er 12 items osv.
        //Det kræver altså, at vi itererer gennem vores Inventory slots for at finde det første ledige slot.
        List<Integer> slotsInUse = new ArrayList<Integer>();
        for (InventoryItem item : inventory.getItems()) {
            slotsInUse.add(item.getSlotNumber());
        }
        for (int slot = 1; slot <= Math.min(inventory.getUnlockedSlots(), inventory.getMaxSlots()); slot = slot + 1) {
            if (!slotsInUse.contains(slot)) {
                return slot;
            }
        }
        throw new IllegalStateException("There are no free inventory slots.");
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
        if (!playerOwnsItem(player, item)) {
            throw new IllegalStateException("This item does not belong to the selected player.");
        }

        //Først tjekker vi om item er equipped. Altså, vi kan godt slette et item fra inventory hvis det er equipped i princippet,
        //men det er lidt simplere at nægte, da vi så ikke også skal fjerne item fra equipment listen hvis det er, og vi skal alligevel
        //lave et tjek om it item er equipped uanset om vi sletter equipped items eller ej. Så dette føles mere elegant.

        if (player.getEquipment().isEquipped(item)) {
            throw new IllegalStateException(
                    "Unequip this item before removing it.");
        }

        //Vi har allerede det specifikke InventoryItem sendt til os i metoden, så vi behøver ikke slå det op og kan direkte manipulere det.
        if (item.getQuantity() > 1) {
            int newQuantity = item.getQuantity() - 1;
            inventoryItemRepository.updateQuantity(item.getId(), newQuantity);
            item.setQuantity(newQuantity);
        } else {
            inventoryItemRepository.delete(item.getId());
            player.getInventory().getItems().remove(item);
        }
    }

    private boolean playerOwnsItem(Player player, InventoryItem item) {
        Inventory inventory = player.getInventory();
        if (inventory == null || inventory.getId() != item.getInventoryId()) {
            return false;
        }
        for (InventoryItem inventoryItem : inventory.getItems()) {
            if (inventoryItem.getId() == item.getId()) {
                return true;
            }
        }
        return false;
    }

    public void unlockSlots(Player player, int amount) throws SQLException {

        if (!canUnlockSlots(player, amount)) {
            throw new IllegalStateException(
                    "Cannot unlock slots. Check your credits and available slot limit.");
        }
        else {
            Inventory inventory = player.getInventory();
            int costToUnlock = amount * inventory.getSlotUnlockCost();
            int newCredits = player.getCredits() - costToUnlock;
            int newUnlockedSlots = inventory.getUnlockedSlots() + amount;

            dbInventoryRepository.updateUnlockedSlots(inventory.getId(), newUnlockedSlots);
            dbPlayerRepository.updateCredits(player.getId(), newCredits);
            player.setCredits(newCredits);
            inventory.setUnlockedSlots(newUnlockedSlots);
        }
    }

    public boolean canUnlockSlots(Player player, int amount) {
        if (amount <= 0) {
            return false;
        }
        if (player.getInventory().getUnlockedSlots() + amount <= player.getInventory().getMaxSlots()) {
            if (player.getCredits() >= amount * player.getInventory().getSlotUnlockCost()) {
                return true;
            }
        }
        return false;
    }
}