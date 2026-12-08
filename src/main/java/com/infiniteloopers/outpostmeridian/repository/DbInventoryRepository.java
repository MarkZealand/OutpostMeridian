package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;
import com.infiniteloopers.outpostmeridian.model.Inventory;
import com.infiniteloopers.outpostmeridian.model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class DbInventoryRepository extends BaseRepository<Inventory> {

    public DbInventoryRepository(DatabaseConnection db) {
        super(db);
    }

    //Mulighed for at opdatere antallet at oplåste slots i inventory.
    //Ingen logik her, da det hører til i service klasserne og vi kun snakker med DB her.
    public void updateUnlockedSlots(int id, int newSlotCount) throws SQLException {
        String sql = "UPDATE " + getTableName() + " SET unlocked_slots = ? WHERE id = ?";
        try (Connection connection = db.get();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, newSlotCount);
            preparedStatement.setInt(2, id);
            if (preparedStatement.executeUpdate() == 0) {
                throw new SQLException("Inventory with id " + id + " does not exist");
            }
        }
    }

    public void updateUnlockState(int playerId, int newCredits, int inventoryId,
                                  int newSlotCount) throws SQLException {
        String updatePlayer = "UPDATE player SET credits = ? WHERE id = ?";
        String updateInventory = "UPDATE inventory SET unlocked_slots = ? WHERE id = ?";

        try (Connection connection = db.get()) {
            connection.setAutoCommit(false);
            try (PreparedStatement playerStatement = connection.prepareStatement(updatePlayer);
                 PreparedStatement inventoryStatement = connection.prepareStatement(updateInventory)) {
                playerStatement.setInt(1, newCredits);
                playerStatement.setInt(2, playerId);
                if (playerStatement.executeUpdate() == 0) {
                    try (PreparedStatement check = connection.prepareStatement(
                            "SELECT 1 FROM player WHERE id = ?")) {
                        check.setInt(1, playerId);
                        try (ResultSet rs = check.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Player with id " + playerId + " does not exist");
                            }
                        }
                    }
                }

                inventoryStatement.setInt(1, newSlotCount);
                inventoryStatement.setInt(2, inventoryId);
                if (inventoryStatement.executeUpdate() == 0) {
                    throw new SQLException("Inventory with id " + inventoryId + " does not exist");
                }

                connection.commit();
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }
    }

    //Vi kan ikke undgå at implementere findByPlayerId, da vi trods alt ofte kender player_id før vi kender til
    //inventory id værdien, som vi bruger som opslag i Repository klassen med findById() metoden.
    public Inventory findByPlayerId(int playerId) throws SQLException {
        String sql = "SELECT * FROM " + getTableName() + " WHERE player_id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                throw new NoSuchElementException(
                        "Inventory for player " + playerId + " findes ikke");
            }
        }
    }

    @Override
    protected String getTableName() {
        return "inventory";
    }

    @Override
    protected Inventory mapRow(ResultSet set) throws SQLException {
        int id = set.getInt("id");
        int playerId = set.getInt("player_id");
        double maxWeightKg = set.getDouble("max_weight_kg");
        int maxSlots = set.getInt("max_slots");
        int unlockedSlots = set.getInt("unlocked_slots");
        int slotUnlockCost = set.getInt("slot_unlock_cost");
        return new Inventory(id, playerId, maxWeightKg, maxSlots, unlockedSlots, slotUnlockCost);
    }


}
