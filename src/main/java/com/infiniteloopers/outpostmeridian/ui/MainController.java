package com.infiniteloopers.outpostmeridian.ui;

import com.infiniteloopers.outpostmeridian.facade.InventoryFacade;
import com.infiniteloopers.outpostmeridian.exception.InventoryWeightLimitException;
import com.infiniteloopers.outpostmeridian.model.InventoryItem;
import com.infiniteloopers.outpostmeridian.model.Player;
import com.infiniteloopers.outpostmeridian.model.enums.ItemCategory;
import com.infiniteloopers.outpostmeridian.model.enums.SortCriteria;
import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.NoSuchElementException;

//MainController håndterer brugerens handlinger fra FXML-visningen.
//Den kalder facaden for at udføre handlinger og opdaterer visningen med resultatet.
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

    //Vi opsætter dropdowns og tabelkolonner her, så inventory-visningen er klar til at blive brugt.
    //Vi gør det i initialize(), fordi JavaFX kalder metoden, når FXML-visningen er indlæst.
    @FXML
    private void initialize() {
        playerSelector.setConverter(new StringConverter<Player>() {
            @Override
            public String toString(Player player) {
                if (player == null) {
                    return "";
                }
                return player.getName() + " (ID: " + player.getId() + ")";
            }

            @Override
            public Player fromString(String value) {
                return null;
            }
        });
        playerSelector.setCellFactory(
                new Callback<ListView<Player>, ListCell<Player>>() {
                    @Override
                    public ListCell<Player> call(ListView<Player> list) {
                        return new ListCell<Player>() {
                            @Override
                            protected void updateItem(Player player, boolean empty) {
                                super.updateItem(player, empty);
                                if (empty || player == null) {
                                    setText(null);
                                } else {
                                    setText(player.getName() + " (ID: " + player.getId() + ")");
                                }
                            }
                        };
                    }
                });

        sort.setItems(FXCollections.observableArrayList(
                "Default sort", "Name", "Weight", "Category", "Value"));
        sort.setValue("Default sort");

        categoryFilter.getItems().add("Filter by category");
        for (ItemCategory category : ItemCategory.values()) {
            categoryFilter.getItems().add(category.name());
        }
        categoryFilter.setValue("Filter by category");

        slotColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, Number>, ObservableValue<Number>>() {
                    @Override
                    public ObservableValue<Number> call(
                            TableColumn.CellDataFeatures<InventoryItem, Number> cell) {
                        return new ReadOnlyObjectWrapper<Number>(cell.getValue().getSlotNumber());
                    }
                });
        nameColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(
                            TableColumn.CellDataFeatures<InventoryItem, String> cell) {
                        return new ReadOnlyStringWrapper(cell.getValue().getItem().getName());
                    }
                });
        weightColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, Number>, ObservableValue<Number>>() {
                    @Override
                    public ObservableValue<Number> call(
                            TableColumn.CellDataFeatures<InventoryItem, Number> cell) {
                        return new ReadOnlyObjectWrapper<Number>(
                                cell.getValue().getItem().getWeightKg());
                    }
                });
        categoryColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(
                            TableColumn.CellDataFeatures<InventoryItem, String> cell) {
                        return new ReadOnlyStringWrapper(
                                cell.getValue().getItem().getCategory().name());
                    }
                });
        quantityColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, Number>, ObservableValue<Number>>() {
                    @Override
                    public ObservableValue<Number> call(
                            TableColumn.CellDataFeatures<InventoryItem, Number> cell) {
                        return new ReadOnlyObjectWrapper<Number>(cell.getValue().getQuantity());
                    }
                });
        equipmentSlotColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(
                            TableColumn.CellDataFeatures<InventoryItem, String> cell) {
                        if (facade == null) {
                            return new ReadOnlyStringWrapper("");
                        }
                        return new ReadOnlyStringWrapper(
                                facade.getEquipmentSlotType(cell.getValue()));
                    }
                });
        equippedColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(
                            TableColumn.CellDataFeatures<InventoryItem, String> cell) {
                        if (facade != null && player != null
                                && facade.isItemEquipped(player, cell.getValue())) {
                            return new ReadOnlyStringWrapper("Equipped");
                        }
                        return new ReadOnlyStringWrapper("");
                    }
                });
        valueColumn.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<InventoryItem, Number>, ObservableValue<Number>>() {
                    @Override
                    public ObservableValue<Number> call(
                            TableColumn.CellDataFeatures<InventoryItem, Number> cell) {
                        return new ReadOnlyObjectWrapper<Number>(
                                cell.getValue().getItem().getItemValue());
                    }
                });

    }

    void setFacade(InventoryFacade facade) {
        this.facade = facade;
        try {
            playerSelector.setItems(FXCollections.observableArrayList(facade.getPlayers()));
            playerSelector.setValue(null);
            clearInventory();
            messageLabel.setText("Select a player to load their inventory.");
        } catch (SQLException | IllegalArgumentException exception) {
            showError(exception);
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
            showError(exception);
        }
    }

    @FXML
    private void addItem() {
        if (!hasPlayer()) {
            return;
        }
        InventoryItem selectedItem = inventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showMessage("Select an item first.");
            return;
        }
        try {
            facade.addItem(player, selectedItem.getItem());
            refreshInventory();
            messageLabel.setText("Added " + selectedItem.getItem().getName() + ".");
        } catch (SQLException | InventoryWeightLimitException
                 | IllegalArgumentException | IllegalStateException exception) {
            showError(exception);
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
            showError(exception);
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
            showError(exception);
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
            showError(exception);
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
            showError(exception);
        }
    }

    @FXML
    private void refreshInventory() {
        if (facade == null || player == null) {
            return;
        }
        ItemCategory category = null;
        String selectedCategory = categoryFilter.getValue();
        if (selectedCategory != null && !"Filter by category".equals(selectedCategory)) {
            category = ItemCategory.valueOf(selectedCategory);
        }
        SortCriteria sortCriteria = null;
        if (sort.getValue() != null && !"Default sort".equals(sort.getValue())) {
            sortCriteria = SortCriteria.valueOf(sort.getValue().toUpperCase());
        }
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
        String text = message;
        if (text == null) {
            text = "An unexpected error occurred.";
        }
        messageLabel.setText(text);
    }

    private void showError(Exception exception) {
        if (exception instanceof NoSuchElementException) {
            showMessage("The selected player's data could not be found.");
        } else {
            showMessage(exception.getMessage());
        }
    }

    private boolean hasPlayer() {
        if (player == null) {
            showMessage("Select a player first.");
            return false;
        }
        return true;
    }


}
