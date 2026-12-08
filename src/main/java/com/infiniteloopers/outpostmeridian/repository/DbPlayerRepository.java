package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;
import com.infiniteloopers.outpostmeridian.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DbPlayerRepository extends BaseRepository<Player> {

    public DbPlayerRepository (DatabaseConnection db) {
        super(db);
    }

    //Gem antallet af credits i databasen for en specifik player
    public void updateCredits(int playerId, int newCredits) throws SQLException {
        String sql = "UPDATE player SET credits = ? WHERE id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, newCredits);
            ps.setInt(2, playerId);
            if (ps.executeUpdate() == 0) {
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
        }
    }

    public int getCredits(int playerId) throws SQLException {
        String sql = "SELECT * FROM player WHERE id = ?";
        try (Connection connection = db.get();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("credits");
                }
            }
        }
        throw new SQLException();
    }

    @Override
    protected String getTableName() {
        return "player";
    }

    //Vi opretter ikke instanser af Inventory eller Equipment i Repository klassen af et par årsager.
    //1. Databasen har ikke disse referencer
    //2. Det ville blande ansvaret, da vi så skulle oprette instanserne her,
    // eller også ville det føre til afhængigheder.
    @Override
    protected Player mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        int credits = rs.getInt("credits");
        return new Player(id,name,credits, null,null);
    }
}