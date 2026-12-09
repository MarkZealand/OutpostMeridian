package com.infiniteloopers.outpostmeridian.model;

//Modellen for equipment-setup, altså den klasse der holder styr på referencer for en given spillers equipment sæt.

public class  Equipment{
    private int id;
    private int playerId;
    private InventoryItem head;
    private InventoryItem body;
    private InventoryItem primaryHand;
    private InventoryItem offHand;

    public Equipment(int id, int playerId, InventoryItem head, InventoryItem body,
                     InventoryItem primaryHand, InventoryItem offHand) {
        this.id = id;
        this.playerId = playerId;
        this.head = head;
        this.body = body;
        this.primaryHand = primaryHand;
        this.offHand = offHand;
    }

    public int getId() {
        return id;
    }

    public int getPlayerId() {
        return playerId;
    }

    public InventoryItem getHead() {
        return head;
    }

    public InventoryItem getBody() {
        return body;
    }

    public InventoryItem getPrimaryHand() {
        return primaryHand;
    }

    public InventoryItem getOffHand() {
        return offHand;
    }

    public boolean isEquipped(InventoryItem item) {
        return item != null
                && ((head != null && head.getId() == item.getId())
                || (body != null && body.getId() == item.getId())
                || (primaryHand != null && primaryHand.getId() == item.getId())
                || (offHand != null && offHand.getId() == item.getId()));
    }

    public void setHead(InventoryItem head) {
        this.head = head;
    }

    public void setBody(InventoryItem body) {
        this.body = body;
    }

    public void setPrimaryHand(InventoryItem primaryHand) {
        this.primaryHand = primaryHand;
    }

    public void setOffHand(InventoryItem offHand) {
        this.offHand = offHand;
    }
}