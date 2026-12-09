package com.infiniteloopers.outpostmeridian.service;


import com.infiniteloopers.outpostmeridian.model.Equipment;
import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.model.enums.HandType;
import com.infiniteloopers.outpostmeridian.model.enums.ItemCategory;
import com.infiniteloopers.outpostmeridian.repository.DbEquipmentRepository;
import com.infiniteloopers.outpostmeridian.repository.DbInventoryItemRepository;
import com.infiniteloopers.outpostmeridian.repository.DbInventoryRepository;
import com.infiniteloopers.outpostmeridian.repository.DbPlayerRepository;

import java.sql.SQLException;

//EquipmentService håndterer reglerne for at udstyre og fjerne udstyr fra en spiller.
//Den kontrollerer blandt andet, om spilleren ejer itemet, og om udstyrspladserne kan bruges.
public class  EquipmentService {

    private final DbPlayerRepository dbPlayerRepository;
    private final DbEquipmentRepository dbEquipmentRepository;
    private final DbInventoryRepository dbInventoryRepository;
    private final DbInventoryItemRepository dbInventoryItemRepository;

    public EquipmentService(DbPlayerRepository dbPlayerRepository, DbEquipmentRepository dbEquipmentRepository, DbInventoryRepository dbInventoryRepository, DbInventoryItemRepository dbInventoryItemRepository) {
        this.dbPlayerRepository = dbPlayerRepository;
        this.dbEquipmentRepository = dbEquipmentRepository;
        this.dbInventoryRepository = dbInventoryRepository;
        this.dbInventoryItemRepository = dbInventoryItemRepository;
    }

    public void equipItem(InventoryItem item, Player player) throws SQLException {
        if (!playerOwnsItem(player, item)) {
            throw new IllegalStateException("This item does not belong to the selected player.");
        }
        if (!canEquip(player, item)) {
            throw new IllegalStateException("This item cannot be equipped in the current setup.");
        }

        String slot = getEquipmentSlotType(item);
        Equipment equipment = player.getEquipment();
        InventoryItem head = equipment.getHead();
        InventoryItem body = equipment.getBody();
        InventoryItem primary = equipment.getPrimaryHand();
        InventoryItem offHand = equipment.getOffHand();

        if (slot.equalsIgnoreCase("head")) {
            head = item;
        } else if (slot.equalsIgnoreCase("body")) {
            body = item;
        } else if (slot.equalsIgnoreCase("primary")) {
            primary = item;
        } else if (slot.equalsIgnoreCase("offHand")) {
            offHand = item;
        }

        saveEquipment(equipment, head, body, primary, offHand);
    }

    public void unequipItem(InventoryItem item, Player player) throws SQLException {
        if (!playerOwnsItem(player, item)) {
            throw new IllegalStateException("This item does not belong to the selected player.");
        }
        Equipment equipment = player.getEquipment();
        InventoryItem head = equipment.getHead();
        InventoryItem body = equipment.getBody();
        InventoryItem primary = equipment.getPrimaryHand();
        InventoryItem offHand = equipment.getOffHand();

        if (head != null && head.getId() == item.getId()) {
            head = null;
        } else if (body != null && body.getId() == item.getId()) {
            body = null;
        } else if (primary != null && primary.getId() == item.getId()) {
            primary = null;
        } else if (offHand != null && offHand.getId() == item.getId()) {
            offHand = null;
        } else {
            throw new IllegalStateException("This item is not equipped.");
        }

        saveEquipment(equipment, head, body, primary, offHand);
    }

    private void saveEquipment(Equipment equipment, InventoryItem head, InventoryItem body,
                               InventoryItem primary, InventoryItem offHand) throws SQLException {
        Equipment updatedEquipment = new Equipment(
                equipment.getId(), equipment.getPlayerId(), head, body, primary, offHand);
        dbEquipmentRepository.update(updatedEquipment);

        equipment.setHead(head);
        equipment.setBody(body);
        equipment.setPrimaryHand(primary);
        equipment.setOffHand(offHand);
    }

    //Vi kontrollerer først, om itemet passer til en udstyrsplads, og om pladsen er ledig.
    //Vi tjekker også to-håndede items, fordi de ikke må kombineres med udstyr i off-hand.
    private boolean canEquip(Player player, InventoryItem item) {
        //Vi tjekker om der er fejl i selve typen af slot
        String slot = getEquipmentSlotType(item);
        if (slot == null) {
            return false;
        }

        if (isItemEquipped(item, player)) {
            return false;
        }

        Equipment eq = player.getEquipment();

        if (slot.equalsIgnoreCase("head")) {
            return eq.getHead() == null;
        }
        if (slot.equalsIgnoreCase("body")) {
            return eq.getBody() == null;
        }
        if (slot.equalsIgnoreCase("primary")) {
            if (eq.getPrimaryHand() != null) {
                return false;
            }
            if (item.getItem().getHandType() == HandType.TWO_HANDED) {
                return eq.getOffHand() == null;
            }
            return true;
        }
        if (slot.equalsIgnoreCase("offHand")) {
            if (eq.getOffHand() != null) {
                return false;
            }
            if (eq.getPrimaryHand() != null
                    && eq.getPrimaryHand().getItem().getHandType() == HandType.TWO_HANDED) {
                return false;
            }
            return true;
        }
        return false;
    }

    public boolean isItemEquipped(InventoryItem item, Player player) {
        Equipment eq = player.getEquipment();
        return eq.isEquipped(item);
    }

    //Hjælpemetode der blot tjekker om player rent faktisk ejer det item der skal equippes.
    //I vores program har vi kun én player, og alle items vi opretter tilhører, men det er vel god praksis uanset.
    private boolean playerOwnsItem(Player player, InventoryItem item) {
        if (player.getInventory() == null) {
            return false;
        }
        if (player.getInventory().getId() != item.getInventoryId()) {
            return false;
        }
        for (InventoryItem inventoryItem : player.getInventory().getItems()) {
            if (inventoryItem.getId() == item.getId()) {
                return true;
            }
        }
        return false;
    }
    //Hjælpemetode der finder frem til hvilken type Item vi har med at gøre, så den kan blive equipped korrekt.
    //Da
    public String getEquipmentSlotType(InventoryItem item) {
        ItemCategory category = item.getItem().getCategory();
        if (category == ItemCategory.HELMET) {
            return "head";
        }
        if (category == ItemCategory.ARMOR) {
            if (item.getItem().getHandType() == HandType.OFF_HAND) {
                return "offHand";
            }
            return "body";
        }
        if (category == ItemCategory.WEAPON || category == ItemCategory.TOOL) {
            HandType handType = item.getItem().getHandType();
            if (handType == HandType.PRIMARY || handType == HandType.TWO_HANDED) {
                return "primary";
            }
            if (handType == HandType.OFF_HAND) {
                return "offHand";
            }
        }
        return null;  // kan ikke equippes
    }

}