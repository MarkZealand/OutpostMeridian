package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;
import com.infiniteloopers.outpostmeridian.model.Equipment;
import com.infiniteloopers.outpostmeridian.model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class DbEquipmentRepository  extends BaseRepository<Equipment> {

    private final DbItemRepository dbItemRepository;

    public DbEquipmentRepository(DatabaseConnection db, DbItemRepository dbItemRepository) {
        super(db);
        this.dbItemRepository = dbItemRepository;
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

    private Item loadItem(Integer itemId) throws SQLException {
        if (itemId == null) {
            return null;
        }
        return dbItemRepository.findById(itemId);
    }

    @Override
    protected Equipment mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int playerId = rs.getInt("player_id");
        return new Equipment(
                id,
                playerId,
                loadItem((Integer) rs.getObject("head_item_id")),
                loadItem((Integer) rs.getObject("body_item_id")),
                loadItem((Integer) rs.getObject("primary_item_id")),
                loadItem((Integer) rs.getObject("offhand_item_id"))
        );
    }

    private Integer getItemId(Item item) {
        if (item == null) {
            return null;
        }
        return item.getId();
    }

    public void update(Equipment equipment) throws SQLException {
        String sql = "UPDATE equipment SET head_item_id = ?, body_item_id = ?, " +
                "primary_item_id = ?, offhand_item_id = ? WHERE id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, getItemId(equipment.getHead()));
            ps.setObject(2, getItemId(equipment.getBody()));
            ps.setObject(3, getItemId(equipment.getPrimaryHand()));
            ps.setObject(4, getItemId(equipment.getOffHand()));
            ps.setInt(5, equipment.getId());
            ps.executeUpdate();
        }
    }

}