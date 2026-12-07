package com.infiniteloopers.outpostmeridian.model;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private int id;
    private int playerId;
    private double maxWeight = 60;
    private int maxSlots = 160;
    private int unlockedSlots = 40;
    private int slotUnlockCost = 10;
    private List<InventoryItem> items = new ArrayList<>();

    public Inventory(int id, int playerId, double maxWeightKg, int maxSlots,
                     int unlockedSlots, int slotUnlockCost) {
        this.id = id;
        this.playerId = playerId;
        this.maxWeight = maxWeightKg;
        this.maxSlots = maxSlots;
        this.unlockedSlots = unlockedSlots;
        this.slotUnlockCost = slotUnlockCost;
    }
    public int getId() {
        return id;
    }
    public int getPlayerId() {
        return playerId;
    }
    public double getMaxWeightKg() {
        return maxWeight;
    }
    public int getMaxSlots() {
        return maxSlots;
    }
    public int getSlotUnlockCost() {
        return slotUnlockCost;
    }
    public List<InventoryItem> getItems() {
        return items;
    }

    public double totalWeight() {
        double total = 0;
        for (InventoryItem item : items) {
            total += item.getItem().getWeightKg() * item.getQuantity();
        }
        return total;
    }

    public boolean isSlotUnlocked(int slotNumber) {
        return slotNumber >= 1 && slotNumber <= unlockedSlots;
    }
    public int getUnlockedSlots() {
        return unlockedSlots;
    }
    public void setUnlockedSlots(int unlockedSlots) {
        this.unlockedSlots = unlockedSlots;
    }



}