package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;
import com.infiniteloopers.outpostmeridian.model.Equipment;
import com.infiniteloopers.outpostmeridian.model.InventoryItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;

//DbEquipmentRepository læser og opdaterer spillerens udstyr i databasen.
//Udstyrspladserne peger på InventoryItem-rækker, som den henter via DbInventoryItemRepository.
public class DbEquipmentRepository  extends BaseRepository<Equipment> {

    private final DbInventoryItemRepository dbInventoryItemRepository;

    public DbEquipmentRepository(DatabaseConnection db, DbInventoryItemRepository dbInventoryItemRepository) {
        super(db);
        this.dbInventoryItemRepository = dbInventoryItemRepository;
    }

    @Override
    protected String getTableName() {
        return "equipment";
    }

    //Ligesom i DbInventoryRepository, skal vi også her kunne bruge spillerens ID til at finde
    //den specifikke tabel af typen Equipment som spilleren er knyttet til.
    public Equipment findByPlayerId(int playerId) throws SQLException {
        String sql = "SELECT * FROM equipment WHERE player_id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                throw new NoSuchElementException(
                        "Equipment tabel for player " + playerId + " findes ikke");
            }
        }
    }

    private InventoryItem loadInventoryItem(Integer inventoryItemId) throws SQLException {
        if (inventoryItemId == null) {
            return null;
        }
        return dbInventoryItemRepository.findById(inventoryItemId);
    }

    @Override
    protected Equipment mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int playerId = rs.getInt("player_id");
        return new Equipment(
                id,
                playerId,
                loadInventoryItem((Integer) rs.getObject("head_inventory_item_id")),
                loadInventoryItem((Integer) rs.getObject("body_inventory_item_id")),
                loadInventoryItem((Integer) rs.getObject("primary_inventory_item_id")),
                loadInventoryItem((Integer) rs.getObject("offhand_inventory_item_id"))
        );
    }

    private Integer getInventoryItemId(InventoryItem item) {
        if (item == null) {
            return null;
        }
        return item.getId();
    }

    public void update(Equipment equipment) throws SQLException {
        String sql = "UPDATE equipment SET head_inventory_item_id = ?, body_inventory_item_id = ?, " +
                "primary_inventory_item_id = ?, offhand_inventory_item_id = ? WHERE id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, getInventoryItemId(equipment.getHead()));
            ps.setObject(2, getInventoryItemId(equipment.getBody()));
            ps.setObject(3, getInventoryItemId(equipment.getPrimaryHand()));
            ps.setObject(4, getInventoryItemId(equipment.getOffHand()));
            ps.setInt(5, equipment.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Equipment with id " + equipment.getId() + " does not exist");
            }
        }
    }

}