package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;
import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbInventoryItemRepository  extends BaseRepository<InventoryItem>  {

    private final DbItemRepository dbItemRepository;

    public DbInventoryItemRepository (DatabaseConnection db, DbItemRepository dbItemRepository) {
        super(db);
        this.dbItemRepository = dbItemRepository;
    }


    public int saveAndReturnId(InventoryItem item) throws SQLException {
        String sql = "INSERT INTO inventory_item (inventory_id, slot_number, item_id, quantity) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getInventoryId());
            ps.setInt(2, item.getSlotNumber());
            ps.setInt(3, item.getItem().getId());
            ps.setInt(4, item.getQuantity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Saving inventory item did not return a generated ID");
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM inventory_item WHERE id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Inventory item with id " + id + " does not exist");
            }
        }
    }

    @Override
    protected String getTableName() {
        return "inventory_item";
    }

    @Override
    protected InventoryItem mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int inventoryId = rs.getInt("inventory_id");
        int slotNumber = rs.getInt("slot_number");
        int quantity = rs.getInt("quantity");
        Integer itemId = (Integer) rs.getObject("item_id");

        Item item = null;
        if (itemId != null) {
            item = dbItemRepository.findById(itemId);
        }

        return new InventoryItem(id, inventoryId, slotNumber, quantity, item);
    }


    public List<InventoryItem> showInventoryItems(int inventoryId) throws SQLException {
        List<InventoryItem> items = new ArrayList<>();
        String sql = "SELECT * FROM inventory_item WHERE inventory_id = ? ORDER BY slot_number ASC";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, inventoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    public void updateQuantity(int id, int newQuantity) throws SQLException {
        String sql = "UPDATE inventory_item SET quantity = ? WHERE id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setInt(2, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Inventory item with id " + id + " does not exist");
            }
        }
    }

    public InventoryItem findByInventoryIdAndItemId(int inventoryId, int itemId)
            throws SQLException {
        String sql = "SELECT * FROM inventory_item " +
                "WHERE inventory_id = ? AND item_id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, inventoryId);
            ps.setInt(2, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                // Det er ikke nødvendigvis et problem der returneres nul.
                // Det kan være hvis der ikke findes en stak i forvejen.
                return null;
            }
        }
    }

}