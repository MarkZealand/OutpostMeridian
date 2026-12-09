package com.infiniteloopers.outpostmeridian.model;

import com.infiniteloopers.outpostmeridian.model.enums.HandType;
import com.infiniteloopers.outpostmeridian.model.enums.ItemCategory;

//Denne klasse definerer reglerne for et givent Item i programmet. Disse items er ikke direkte knyttet til hverken spiller eller inventory.
//Selve Item modellen har derfor referencer og værdier for navn, vægt, kategori og typen af equipment,
//ligesom det også er her vi vælger om man kan tilføje flere af samme item til en stak eller ej.
//Når et Item bliver tilføjet til Inventory, bliver der oprettet en unik instans af InventoryItem der henviser til Item klassen.

public class Item {

    public static final int MAX_STACK_LIMIT = 20;

    private int id;
    private String name;
    private double weightKg;
    private ItemCategory category;
    private HandType handType;
    private int maxStack;
    private int itemValue;

    public Item(int id, String name, double weightKg, ItemCategory category,
                HandType handType, int maxStack, int itemValue) {
        if (maxStack < 1) {
            throw new IllegalArgumentException("maxStack must be at least 1");
        }
        if (maxStack > MAX_STACK_LIMIT) {
            throw new IllegalArgumentException("maxStack cannot exceed " + MAX_STACK_LIMIT);
        }
        this.id = id;
        this.name = name;
        this.weightKg = weightKg;
        this.category = category;
        this.handType = handType;
        this.maxStack = maxStack;
        this.itemValue = itemValue;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public ItemCategory getCategory() {
        return category;
    }
    public HandType getHandType() {
        return handType;
    }
    public int getMaxStack() {
        return maxStack;
    }
    public int getItemValue() {
        return itemValue;
    }
}