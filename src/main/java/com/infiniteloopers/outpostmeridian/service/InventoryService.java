package com.infiniteloopers.outpostmeridian.service;

import com.infiniteloopers.outpostmeridian.model.Inventory;
import com.infiniteloopers.outpostmeridian.model.Item;
import com.infiniteloopers.outpostmeridian.repository.*;

public class InventoryService {

    private final DbPlayerRepository dbPlayerRepository;
    private final DbEquipmentRepository dbEquipmentRepository;
    private final DbInventoryItemRepository dbInventoryItemRepository;
    private final DbInventoryRepository dbInventoryRepository;
    private final DbItemRepository  dbItemRepository;

    public InventoryService(DbPlayerRepository dbPlayerRepository, DbEquipmentRepository dbEquipmentRepository, DbInventoryItemRepository dbInventoryItemRepository, DbInventoryRepository dbInventoryRepository, DbItemRepository dbItemRepository) {
        this.dbPlayerRepository = dbPlayerRepository;
        this.dbEquipmentRepository = dbEquipmentRepository;
        this.dbInventoryItemRepository = dbInventoryItemRepository;
        this.dbInventoryRepository = dbInventoryRepository;
        this.dbItemRepository = dbItemRepository;
    }

    public void addItemToInventory(Inventory inventory, Item item){

    }
    public void removeItemFromInventory(Inventory inventory, Item item) {

    }
    public void unlockSlots(Inventory inventory, int amount) {

    }
    public boolean canUnlockSlots(Inventory inventory, int amount) {
        return dependsOnTheCode;
    }
}
