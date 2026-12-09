package com.infiniteloopers.outpostmeridian.model;

//Modelklassen for en Player der definerer et par referencer og værdier unikke for hver spiller i programmet.
//Hver spiller vi opretter får tildelt en unik instans af både et Inventory og Equipment.

public class Player {
    private int id;
    private String name;
    private int credits;
    private Inventory inventory;
    private Equipment equipment;

    public Player(int id, String name, int credits, Inventory inventory, Equipment equipment) {
        this.id = id;
        this.name = name;
        this.credits = credits;
        this.inventory = inventory;
        this.equipment = equipment;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }

}