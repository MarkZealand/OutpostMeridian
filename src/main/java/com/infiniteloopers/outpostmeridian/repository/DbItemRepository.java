package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;
import com.infiniteloopers.outpostmeridian.model.enums.HandType;
import com.infiniteloopers.outpostmeridian.model.enums.ItemCategory;
import com.infiniteloopers.outpostmeridian.model.Item;

import java.sql.*;

//DbItemRepository læser Item-objekter fra databasen.
//BaseRepository står for de fælles opslag, mens denne klasse oversætter rækker til Item-objekter.
public class DbItemRepository extends BaseRepository<Item> {

    public DbItemRepository(DatabaseConnection db) {
        super(db);
    }

    //Override af mapRow() så vi kan oprette et nyt Item objekt med de specifikke værdier fra databasen
    @Override
    protected Item mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        double weightKg = rs.getDouble("weight_kg");
        ItemCategory category = ItemCategory.valueOf(rs.getString("category"));
        HandType handType = HandType.valueOf(rs.getString("hand_type"));
        int maxStack = rs.getInt("max_stack");
        int itemValue = rs.getInt("item_value");
        return new Item(id, name, weightKg, category, handType, maxStack, itemValue);
    }

    //Nødvendig for at få navnet på item tabellen
    @Override
    protected String getTableName() {
        return "item";
    }

}