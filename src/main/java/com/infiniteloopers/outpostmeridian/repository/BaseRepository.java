package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

//BaseRepository indeholder fælles databaseopslag, som de konkrete repositories kan genbruge.
//De konkrete repositories angiver tabelnavn og hvordan en datarække bliver lavet om til et objekt.
//Klassen indeholder generel databaseadgang, men ikke regler for progammets funktioner
//Vi har valgt at lave BaseRepository til en superklasse for at demonstrere polymorfi/arv
//I BaseRepository<T> betyder <T> en generisk type, der altså kan fungere som InventoryItem, Item eller et andet objekt.
public abstract class BaseRepository<T> {

    //Opretter en konstant reference til DB forbindelsen når man kører BaseRepository constructoren
    protected final DatabaseConnection db;
    public BaseRepository(DatabaseConnection db) {
        this.db = db;
    }

    public T findById(int id) throws SQLException {
        String sql = "SELECT * FROM " + getTableName() + " WHERE id = ?";
        try (Connection connection = db.get();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NoSuchElementException(getTableName() + " med id " + id + " findes ikke");
            }
        }
    }

    public List<T> findAll() throws SQLException {
        String sql = "SELECT * FROM " + getTableName();
        List<T> result = new ArrayList<T>();
        try (Connection connection = db.get();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    protected abstract String getTableName() ;
    protected abstract T mapRow(ResultSet set) throws SQLException;
}
