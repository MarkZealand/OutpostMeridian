package com.infiniteloopers.outpostmeridian.ui;

import com.infiniteloopers.outpostmeridian.config.DatabaseConnection;
import com.infiniteloopers.outpostmeridian.facade.InventoryFacade;
import com.infiniteloopers.outpostmeridian.repository.DbEquipmentRepository;
import com.infiniteloopers.outpostmeridian.repository.DbInventoryItemRepository;
import com.infiniteloopers.outpostmeridian.repository.DbInventoryRepository;
import com.infiniteloopers.outpostmeridian.repository.DbItemRepository;
import com.infiniteloopers.outpostmeridian.repository.DbPlayerRepository;
import com.infiniteloopers.outpostmeridian.service.EquipmentService;
import com.infiniteloopers.outpostmeridian.service.InventoryService;
import com.infiniteloopers.outpostmeridian.service.PlayerService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

//MainApp starter JavaFX-vinduet og opretter programmets repositories, services og facade.
//Derefter indlæser den FXML-visningen og giver controlleren adgang til facaden.
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseConnection database = new DatabaseConnection();

        DbItemRepository itemRepository = new DbItemRepository(database);
        DbPlayerRepository playerRepository = new DbPlayerRepository(database);
        DbInventoryRepository inventoryRepository = new DbInventoryRepository(database);
        DbInventoryItemRepository inventoryItemRepository =
                new DbInventoryItemRepository(database, itemRepository);
        DbEquipmentRepository equipmentRepository =
                new DbEquipmentRepository(database, inventoryItemRepository);

        PlayerService playerService = new PlayerService(
                playerRepository, equipmentRepository, inventoryItemRepository, inventoryRepository);
        InventoryService inventoryService = new InventoryService(
                inventoryRepository, playerRepository, inventoryItemRepository);
        EquipmentService equipmentService = new EquipmentService(
                playerRepository, equipmentRepository, inventoryRepository, inventoryItemRepository);
        InventoryFacade facade = new InventoryFacade(
                playerService, inventoryService, equipmentService, itemRepository);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/infiniteloopers/outpostmeridian/MainView.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.setFacade(facade);

        stage.setTitle("Outpost Meridian - Inventory");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
