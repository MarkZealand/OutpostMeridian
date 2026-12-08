package com.infiniteloopers.outpostmeridian.service;

import com.infiniteloopers.outpostmeridian.model.Equipment;
import com.infiniteloopers.outpostmeridian.model.Inventory;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.repository.*;

import java.sql.SQLException;
import java.util.List;

public class PlayerService {

    //Vi bliver nødt til at have en reference til disse 4 repositories for at loade en player og manipulere credits.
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

    public void addCredits(Player player, int amount) throws SQLException {
        int newCreditValue = amount + dbPlayerRepository.getCredits(player.getId());
        dbPlayerRepository.updateCredits(player.getId(), newCreditValue);
        player.setCredits(newCreditValue);
    }

    public void removeCredits(Player player, int amount) throws SQLException {
        int currentCredits = dbPlayerRepository.getCredits(player.getId());
        if (amount > currentCredits) {
            throw new IllegalArgumentException("Not enough credits");
        }
        int newCreditValue = currentCredits - amount;
        dbPlayerRepository.updateCredits(player.getId(), newCreditValue);
        player.setCredits(newCreditValue);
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