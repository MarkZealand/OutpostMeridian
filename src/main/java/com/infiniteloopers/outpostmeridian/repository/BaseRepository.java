package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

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
        List<T> result = new ArrayList<>();
        try (Connection connection = db.get();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public void save(T entity) throws SQLException {
        throw new UnsupportedOperationException(
                getClass().getSimpleName() + " understøtter ikke save");
    }

    public void delete(int id) throws SQLException {
        throw new UnsupportedOperationException(
                getClass().getSimpleName() + " understøtter ikke delete");
    }


    protected abstract String getTableName() ;
    protected abstract T mapRow(ResultSet set) throws SQLException;

}
