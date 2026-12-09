package com.infiniteloopers.outpostmeridian.repository;

import com.infiniteloopers.outpostmeridian.model.InventoryItem;

import java.sql.SQLException;

//InventoryItemRepository beskriver de databasehandlinger, som InventoryService skal bruge.
//Interfacet gør, at servicen ikke behøver kende den konkrete databaseklasse.
public interface InventoryItemRepository {
    int saveAndReturnId(InventoryItem item) throws SQLException;

    void delete(int id) throws SQLException;

    void updateQuantity(int id, int newQuantity) throws SQLException;
}
