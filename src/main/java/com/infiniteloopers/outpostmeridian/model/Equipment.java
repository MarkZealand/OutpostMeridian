package com.infiniteloopers.outpostmeridian.model;

public class  Equipment{
    private int id;
    private int playerId;
    private Item head;
    private Item body;
    private Item primaryHand;
    private Item offHand;

    public Equipment(int id, int playerId, Item head, Item body, Item primaryHand, Item offHand) {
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

    public Item getHead() {
        return head;
    }

    public Item getBody() {
        return body;
    }

    public Item getPrimaryHand() {
        return primaryHand;
    }

    public Item getOffHand() {
        return offHand;
    }

    public boolean isEquipped(Item item) {
        return item != null
                && ((head != null && head.getId() == item.getId())
                || (body != null && body.getId() == item.getId())
                || (primaryHand != null && primaryHand.getId() == item.getId())
                || (offHand != null && offHand.getId() == item.getId()));
    }

    public void setHead(Item head) {
        this.head = head;
    }

    public void setBody(Item body) {
        this.body = body;
    }

    //Skal tjekke om twohand eller ej...
    public void setPrimaryHand(Item primaryHand) {
        this.primaryHand = primaryHand;
    }

    public void setOffHand(Item offHand) {
        this.offHand = offHand;
    }
}