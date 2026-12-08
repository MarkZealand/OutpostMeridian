package com.infiniteloopers.outpostmeridian.facade;

import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Item;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.model.enums.ItemCategory;
import com.infiniteloopers.outpostmeridian.model.enums.SortCriteria;
import com.infiniteloopers.outpostmeridian.repository.DbItemRepository;
import com.infiniteloopers.outpostmeridian.service.EquipmentService;
import com.infiniteloopers.outpostmeridian.service.InventoryService;
import com.infiniteloopers.outpostmeridian.service.PlayerService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class InventoryFacade {

    private final PlayerService playerService;
    private final InventoryService inventoryService;
    private final EquipmentService equipmentService;
    private final DbItemRepository dbItemRepository;

    public InventoryFacade(PlayerService playerService, InventoryService inventoryService,
                           EquipmentService equipmentService, DbItemRepository dbItemRepository) {
        this.playerService = playerService;
        this.inventoryService = inventoryService;
        this.equipmentService = equipmentService;
        this.dbItemRepository = dbItemRepository;
    }

    public Player loadPlayer(int playerId) throws SQLException {
        return playerService.loadPlayer(playerId);
    }

    public List<Player> getPlayers() throws SQLException {
        return playerService.getPlayers();
    }

    public void addRandomItem(Player player) throws SQLException {
        List<Item> items = dbItemRepository.findAll();
        if (items.isEmpty()) {
            throw new IllegalStateException("There are no items in the database");
        }
        Item item = items.get(ThreadLocalRandom.current().nextInt(items.size()));
        inventoryService.addItemToInventory(player.getInventory(), item);
    }

    public void removeItem(Player player, InventoryItem item) throws SQLException {
        inventoryService.removeItemFromInventory(player, item);
    }

    public void equipItem(Player player, InventoryItem item) throws SQLException {
        equipmentService.equipItem(item, player);
    }

    public void unequipItem(Player player, InventoryItem item) throws SQLException {
        equipmentService.unequipItem(item, player);
    }

    public void unlockSlots(Player player, int amount) throws SQLException {
        inventoryService.unlockSlots(player, amount);
    }

    public boolean canUnlockSlots(Player player, int amount) {
        return inventoryService.canUnlockSlots(player, amount);
    }

    public List<InventoryItem> getDisplayItems(Player player, ItemCategory category,
                                                SortCriteria sortCriteria) {
        List<InventoryItem> items = new ArrayList<>(player.getInventory().getItems());
        if (category != null) {
            items.removeIf(item -> item.getItem().getCategory() != category);
        }

        if (sortCriteria != null) {
            Comparator<InventoryItem> comparator = switch (sortCriteria) {
                case NAME -> Comparator.comparing(item -> item.getItem().getName(), String.CASE_INSENSITIVE_ORDER);
                case WEIGHT -> Comparator.comparingDouble(item -> item.getItem().getWeightKg());
                case CATEGORY -> Comparator.comparing(item -> item.getItem().getCategory().name());
                case VALUE -> Comparator.comparingInt(item -> item.getItem().getItemValue());
            };
            items.sort(comparator);
        }
        return items;
    }

    public boolean isItemEquipped(Player player, InventoryItem item) {
        return player.getEquipment().isEquipped(item);
    }

    public String getEquipmentSlotType(InventoryItem item) {
        String slot = equipmentService.getEquipmentSlotType(item);
        if (slot == null) {
            return "Not equippable";
        }
        return switch (slot) {
            case "head" -> "Head";
            case "body" -> "Body";
            case "primary" -> "Primary";
            case "offHand" -> "Off-hand";
            default -> "Not equippable";
        };
    }

}
