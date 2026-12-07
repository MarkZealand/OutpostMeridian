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

public class DbInventoryItemRepository extends BaseRepository<InventoryItem> {

    private final DbItemRepository dbItemRepository;

    public DbInventoryItemRepository(DatabaseConnection db, DbItemRepository dbItemRepository) {
        super(db);
        this.dbItemRepository = dbItemRepository;
    }

    public List<InventoryItem> showInventoryItems(int inventoryId) throws SQLException {
        List<InventoryItem> inventoryItems = new ArrayList<>();
        String sql = "SELECT * FROM " + getTableName() + " WHERE inventory_id = ?";
        try (Connection connection = db.get();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet set = statement.executeQuery()) {
                while(set.next()) {
                    inventoryItems.add(mapRow(set));
                }
            }
        }
        return inventoryItems;
    }

    public void deleteInventoryItem(int id) throws SQLException {
        String sql = "DELETE FROM " + getTableName() + " WHERE id = ?";
        try (Connection connection = db.get();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    @Override
    protected String getTableName() {
        return "inventory_item";
    }

    //Mikkel: hvorfor ikke private? Og er public eller protected så bedre?
    @Override
    public InventoryItem mapRow(ResultSet set) throws SQLException {
        int id = set.getInt("id");
        int inventoryId = set.getInt("inventory_id");
        int slotNumber = set.getInt("slot_number");
        int quantity = set.getInt("quantity");
        int itemId = set.getInt("item_id");
        Item item = dbItemRepository.findById(itemId);

        return new InventoryItem(id, inventoryId, slotNumber, quantity, item);
    }
}