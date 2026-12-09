package com.infiniteloopers.outpostmeridian.model;

import java.util.ArrayList;
import java.util.List;

//Inventory modellen der holder styr på de overordnede regler og referencer for et inventory.
//Da hver spiller skal kunne have et inventory, har vi en public konstruktør der udover reglerne også kræver et playerId.
//Klassen har et par standard getters, men også en udregning af den samlede vægt af InventoryItems, og mulighed for at sette antal af unlockedSlots.

public class Inventory {
    private int id;
    private int playerId;
    private double maxWeight = 60;
    private int maxSlots = 160;
    private int unlockedSlots = 40;
    private int slotUnlockCost = 10;
    private List<InventoryItem> items = new ArrayList<InventoryItem>();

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
            total = total + item.getItem().getWeightKg() * item.getQuantity();
        }
        return total;
    }

    public int getUnlockedSlots() {
        return unlockedSlots;
    }
    public void setUnlockedSlots(int unlockedSlots) {
        this.unlockedSlots = unlockedSlots;
    }



}