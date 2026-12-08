package com.infiniteloopers.outpostmeridian.ui;

import com.infiniteloopers.outpostmeridian.facade.InventoryFacade;
import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.model.enums.ItemCategory;
import com.infiniteloopers.outpostmeridian.model.enums.SortCriteria;
import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.NoSuchElementException;

public class MainController {

    @FXML private ComboBox<Player> playerSelector;
    @FXML private Label playerCredits;
    @FXML private Label inventoryWeight;
    @FXML private Label inventorySlots;
    @FXML private Label messageLabel;

    @FXML private TableView<InventoryItem> inventoryTable;
    @FXML private TableColumn<InventoryItem, Number> slotColumn;
    @FXML private TableColumn<InventoryItem, String> nameColumn;
    @FXML private TableColumn<InventoryItem, Number> weightColumn;
    @FXML private TableColumn<InventoryItem, String> categoryColumn;
    @FXML private TableColumn<InventoryItem, Number> quantityColumn;
    @FXML private TableColumn<InventoryItem, String> equipmentSlotColumn;
    @FXML private TableColumn<InventoryItem, String> equippedColumn;
    @FXML private TableColumn<InventoryItem, Number> valueColumn;

    @FXML private ComboBox<String> sort;
    @FXML private ComboBox<String> categoryFilter;

    private InventoryFacade facade;
    private Player player;

    @FXML
    private void initialize() {
        playerSelector.setConverter(new StringConverter<>() {
            @Override
            public String toString(Player player) {
                return player == null ? "" : player.getName() + " (ID: " + player.getId() + ")";
            }

            @Override
            public Player fromString(String value) {
                return null;
            }
        });
        playerSelector.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                setText(empty || player == null
                        ? null : player.getName() + " (ID: " + player.getId() + ")");
            }
        });

        sort.setItems(FXCollections.observableArrayList(
                "Standard sortering", "Name", "Weight", "Category", "Value"));
        sort.setValue("Standard sortering");

        categoryFilter.getItems().add("All categories");
        for (ItemCategory category : ItemCategory.values()) {
            categoryFilter.getItems().add(category.name());
        }
        categoryFilter.setValue("All categories");

        slotColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getSlotNumber()));
        nameColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getItem().getName()));
        weightColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getItem().getWeightKg()));
        categoryColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getItem().getCategory().name()));
        quantityColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getQuantity()));
        equipmentSlotColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(facade == null
                        ? "" : facade.getEquipmentSlotType(cell.getValue())));
        equippedColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(facade != null && player != null
                        && facade.isItemEquipped(player, cell.getValue()) ? "Equipped" : ""));
        valueColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getItem().getItemValue()));
    }

    void setFacade(InventoryFacade facade) {
        this.facade = facade;
        try {
            playerSelector.setItems(FXCollections.observableArrayList(facade.getPlayers()));
            playerSelector.setValue(null);
            clearInventory();
            messageLabel.setText("Select a player to load their inventory.");
        } catch (SQLException | IllegalArgumentException exception) {
            showMessage(exception.getMessage());
        }
    }

    @FXML
    private void selectPlayer() {
        Player selectedPlayer = playerSelector.getValue();
        if (selectedPlayer == null) {
            player = null;
            clearInventory();
            messageLabel.setText("Select a player to load their inventory.");
            return;
        }

        try {
            player = facade.loadPlayer(selectedPlayer.getId());
            refreshInventory();
            messageLabel.setText("Loaded " + player.getName() + ".");
        } catch (SQLException | NoSuchElementException | IllegalArgumentException exception) {
            player = null;
            clearInventory();
            showMessage(exception.getMessage());
        }
    }

    @FXML
    private void addRandomItem() {
        if (!hasPlayer()) {
            return;
        }
        try {
            facade.addRandomItem(player);
            refreshInventory();
            messageLabel.setText("Added a random item.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            showMessage(exception.getMessage());
        }
    }

    @FXML
    private void removeItem() {
        if (!hasPlayer()) {
            return;
        }
        InventoryItem selectedItem = inventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showMessage("Select an item first.");
            return;
        }
        try {
            facade.removeItem(player, selectedItem);
            refreshInventory();
            messageLabel.setText("Removed one item.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            showMessage(exception.getMessage());
        }
    }

    @FXML
    private void equipItem() {
        if (!hasPlayer()) {
            return;
        }
        InventoryItem selectedItem = inventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showMessage("Select an item first.");
            return;
        }
        try {
            facade.equipItem(player, selectedItem);
            refreshInventory();
            messageLabel.setText("Item equipped.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            showMessage(exception.getMessage());
        }
    }

    @FXML
    private void unequipItem() {
        if (!hasPlayer()) {
            return;
        }
        InventoryItem selectedItem = inventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showMessage("Select an item first.");
            return;
        }
        try {
            facade.unequipItem(player, selectedItem);
            refreshInventory();
            messageLabel.setText("Item unequipped.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            showMessage(exception.getMessage());
        }
    }

    @FXML
    private void unlockSlot() {
        if (!hasPlayer()) {
            return;
        }
        try {
            facade.unlockSlots(player, 1);
            refreshInventory();
            messageLabel.setText("Unlocked one slot.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            showMessage(exception.getMessage());
        }
    }

    @FXML
    private void refreshInventory() {
        if (facade == null || player == null) {
            return;
        }
        ItemCategory category = "All categories".equals(categoryFilter.getValue())
                ? null : ItemCategory.valueOf(categoryFilter.getValue());
        SortCriteria sortCriteria = sort.getValue() == null
                || "Standard sortering".equals(sort.getValue())
                ? null : SortCriteria.valueOf(sort.getValue().toUpperCase());
        inventoryTable.setItems(FXCollections.observableArrayList(
                facade.getDisplayItems(player, category, sortCriteria)));
        inventoryTable.refresh();
        playerCredits.setText("Credits: " + player.getCredits());
        inventoryWeight.setText(String.format("Weight: %.2f / %.2f kg",
                player.getInventory().totalWeight(), player.getInventory().getMaxWeightKg()));
        inventorySlots.setText("Slots: " + player.getInventory().getItems().size()
                + " / " + player.getInventory().getUnlockedSlots());
    }

    private void clearInventory() {
        inventoryTable.getItems().clear();
        playerCredits.setText("Credits: -");
        inventoryWeight.setText("Weight: -");
        inventorySlots.setText("Slots: -");
    }

    private void showMessage(String message) {
        String text = message == null ? "An unexpected error occurred." : message;
        messageLabel.setText(text);
    }

    private boolean hasPlayer() {
        if (player == null) {
            showMessage("Select a player first.");
            return false;
        }
        return true;
    }
}
