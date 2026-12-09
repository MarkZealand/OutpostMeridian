package com.infiniteloopers.outpostmeridian.service;

import com.infiniteloopers.outpostmeridian.model.Equipment;
import com.infiniteloopers.outpostmeridian.model.Inventory;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.repository.*;

import java.sql.SQLException;
import java.util.List;

//PlayerService samler logik for at hente spillere og samle deres tilknyttede data.
//Den bruger repositories til at hente Player, Inventory, InventoryItem og Equipment fra databasen.
public class PlayerService {

    //Vi bruger disse repositories til at hente en player og dens inventory og equipment.
    //De har brug for at kunne hente og opdatere data i databasen.
    //DErfor skal vi sende disse referencer med når vi kalder PlayerService konstrktøren.

    private final DbPlayerRepository dbPlayerRepository;
    private final DbEquipmentRepository dbEquipmentRepository;
    private final DbInventoryItemRepository dbInventoryItemRepository;
    private final DbInventoryRepository dbInventoryRepository;

    public PlayerService(DbPlayerRepository dbPlayerRepository, DbEquipmentRepository dbEquipmentRepository, DbInventoryItemRepository dbInventoryItemRepository, DbInventoryRepository dbInventoryRepository) {
        this.dbPlayerRepository = dbPlayerRepository;
        this.dbEquipmentRepository = dbEquipmentRepository;
        this.dbInventoryItemRepository = dbInventoryItemRepository;
        this.dbInventoryRepository = dbInventoryRepository;
    }

    public Player loadPlayer(int id) throws SQLException {
        //Takket være override af mapRow() opretter vi her et nyt player objekt.
        Player player = dbPlayerRepository.findById(id);
        //Da vi ikke i databasen kender til instanserne af equipment og inventory, skal de tilknyttes i koden.
        //Vi søger med spillerens ID i de to repositories for at knytte dem korrekt sammen.
        Equipment equipment = dbEquipmentRepository.findByPlayerId(id);
        Inventory inventory = dbInventoryRepository.findByPlayerId(id);
        inventory.getItems().addAll(dbInventoryItemRepository.showInventoryItems(inventory.getId()));
        //Og herefter sætter vi så det nye player objekts manglende referencer.
        player.setEquipment(equipment);
        player.setInventory(inventory);
        return player;
    }

    public List<Player> getPlayers() throws SQLException {
        return dbPlayerRepository.findAll();
    }
}