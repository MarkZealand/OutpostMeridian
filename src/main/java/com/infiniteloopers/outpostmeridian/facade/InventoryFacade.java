package com.infiniteloopers.outpostmeridian.facade;

import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Item;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.model.enums.ItemCategory;
import com.infiniteloopers.outpostmeridian.model.enums.SortCriteria;
import com.infiniteloopers.outpostmeridian.exception.InventoryWeightLimitException;
import com.infiniteloopers.outpostmeridian.repository.DbItemRepository;
import com.infiniteloopers.outpostmeridian.service.EquipmentService;
import com.infiniteloopers.outpostmeridian.service.InventoryService;
import com.infiniteloopers.outpostmeridian.service.PlayerService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

//InventoryFacade klassen har ansvar for at samle metoder fra de tre service klasser og give en enkel "API" til UI laget.
//Med andre ord, så styrer klassen altså UI handlinger på tværs af services, så controlleren ikke skal kalde dem direkte.
//Det er også her i facaden at vi bruger BubbleSort metoden, som så kan kaldes i UI for eksempel af MainController til FXML
//men BubbleSort kunne også kaldes af CLI eller anden UI implementation for den sags skyld.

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

    public void addRandomItem(Player player) throws SQLException, InventoryWeightLimitException {
        List<Item> items = dbItemRepository.findAll();
        if (items.isEmpty()) {
            throw new IllegalStateException("There are no items available to add.");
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

    //Vi laver en kopi af spillerens items, så filtrering og sortering ikke ændrer selve inventory-listen.
    //Derefter kan UI'et få vist listen med den valgte kategori og sortering.
    public List<InventoryItem> getDisplayItems(Player player, ItemCategory category,
                                                SortCriteria sortCriteria) {
        List<InventoryItem> items =
                new ArrayList<InventoryItem>(player.getInventory().getItems());
        if (category != null) {
            List<InventoryItem> filteredItems = new ArrayList<InventoryItem>();
            for (InventoryItem item : items) {
                if (item.getItem().getCategory() == category) {
                    filteredItems.add(item);
                }
            }
            items = filteredItems;
        }

        if (sortCriteria != null) {
            bubbleSort(items, sortCriteria);
        }
        return items;
    }

    //Vi bruger BubbleSort, hvor vi sammenligner naboer og bytter dem, indtil listen er sorteret.
    //Vi valgte denne simple løsning, så sorteringsmetoden også er synlig og let at følge i projektet.
    //Sorteringsreglen vælges direkte ud fra SortCriteria, vores enum liste.
    public static void bubbleSort(List<InventoryItem> items, SortCriteria sortCriteria) {
        int loopsLeft = items.size();
        boolean swapped;
        for (int x = 0; x < items.size() - 1; x = x + 1) {
            swapped = false;

            for (int i = 0; i < loopsLeft - 1; i = i + 1) {
                if (shouldSwap(items.get(i), items.get(i + 1), sortCriteria)) {
                    InventoryItem temp = items.get(i);
                    items.set(i, items.get(i + 1));
                    items.set(i + 1, temp);
                    swapped = true;
                }
            }

            loopsLeft = loopsLeft - 1;
            if (!swapped) {
                break;
            }
        }
    }

    private static boolean shouldSwap(
            InventoryItem first, InventoryItem second, SortCriteria sortCriteria) {
        if (sortCriteria == SortCriteria.NAME) {
            return first.getItem().getName().compareToIgnoreCase(second.getItem().getName()) > 0;
        }
        if (sortCriteria == SortCriteria.WEIGHT) {
            return first.getItem().getWeightKg() > second.getItem().getWeightKg();
        }
        if (sortCriteria == SortCriteria.CATEGORY) {
            return first.getItem().getCategory().name()
                    .compareTo(second.getItem().getCategory().name()) > 0;
        }
        if (sortCriteria == SortCriteria.VALUE) {
            return first.getItem().getItemValue() > second.getItem().getItemValue();
        }
        throw new IllegalArgumentException("Unknown sort criteria.");
    }

    public boolean isItemEquipped(Player player, InventoryItem item) {
        return player.getEquipment().isEquipped(item);
    }

    public String getEquipmentSlotType(InventoryItem item) {
        String slot = equipmentService.getEquipmentSlotType(item);
        if (slot == null) {
            return "Not equippable";
        }
        if ("head".equals(slot)) {
            return "Head";
        }
        if ("body".equals(slot)) {
            return "Body";
        }
        if ("primary".equals(slot)) {
            return "Primary";
        }
        if ("offHand".equals(slot)) {
            return "Off-hand";
        }
        return "Not equippable";
    }

}
