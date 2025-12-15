package lt.vgtu.fooddelivery.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lt.vgtu.fooddelivery.model.Dish;
import lt.vgtu.fooddelivery.model.DishCategory;
import lt.vgtu.fooddelivery.model.Restaurant;
import lt.vgtu.fooddelivery.model.User;
import lt.vgtu.fooddelivery.repository.DishRepository;
import lt.vgtu.fooddelivery.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RestaurantOwnerDashboard {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private LoginWindow loginWindow;

    private TableView<Restaurant> restaurantTable;
    private TableView<Dish> dishTable;
    private ObservableList<Restaurant> restaurantData;
    private ObservableList<Dish> dishData;
    private User currentUser;

    public void show(Stage stage, User user) {
        this.currentUser = user;
        stage.setTitle("Restaurant Owner Dashboard - " + user.getUsername());

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Top: Title
        Label titleLabel = new Label("Restoranų valdymas");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        VBox topBox = new VBox(10, titleLabel);
        topBox.setPadding(new Insets(10));
        root.setTop(topBox);

        // Center: TabPane with Restaurants and Dishes tabs
        TabPane tabPane = new TabPane();

        // Tab 1: Restaurants
        Tab restaurantsTab = new Tab("Mano restoranai");
        restaurantsTab.setClosable(false);

        VBox restaurantsBox = new VBox(10);
        restaurantsBox.setPadding(new Insets(10));

        restaurantTable = new TableView<>();
        restaurantData = FXCollections.observableArrayList();
        restaurantTable.setItems(restaurantData);

        TableColumn<Restaurant, Integer> restIdCol = new TableColumn<>("ID");
        restIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        restIdCol.setPrefWidth(50);

        TableColumn<Restaurant, String> restNameCol = new TableColumn<>("Pavadinimas");
        restNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        restNameCol.setPrefWidth(200);

        TableColumn<Restaurant, String> restAddressCol = new TableColumn<>("Adresas");
        restAddressCol.setCellValueFactory(cellData -> {
            String address = cellData.getValue().getAddress();
            return new SimpleStringProperty(address != null ? address : "");
        });
        restAddressCol.setPrefWidth(250);

        TableColumn<Restaurant, String> restStatusCol = new TableColumn<>("Statusas");
        restStatusCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getIsActive() ? "Aktyvus" : "Neaktyvus")
        );
        restStatusCol.setPrefWidth(100);

        restaurantTable.getColumns().addAll(restIdCol, restNameCol, restAddressCol, restStatusCol);

        HBox restButtonBox = new HBox(10);
        Button addRestButton = new Button("Pridėti restoraną");
        addRestButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button refreshRestButton = new Button("Atnaujinti");
        restButtonBox.getChildren().addAll(addRestButton, refreshRestButton);

        restaurantsBox.getChildren().addAll(restaurantTable, restButtonBox);
        restaurantsTab.setContent(restaurantsBox);

        // Tab 2: Dishes
        Tab dishesTab = new Tab("Patiekalai");
        dishesTab.setClosable(false);

        VBox dishesBox = new VBox(10);
        dishesBox.setPadding(new Insets(10));

        ComboBox<Restaurant> restaurantCombo = new ComboBox<>();
        restaurantCombo.setPromptText("Pasirinkite restoraną...");
        HBox dishFilterBox = new HBox(10, new Label("Restoranas:"), restaurantCombo);

        dishTable = new TableView<>();
        dishData = FXCollections.observableArrayList();
        dishTable.setItems(dishData);

        TableColumn<Dish, Integer> dishIdCol = new TableColumn<>("ID");
        dishIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        dishIdCol.setPrefWidth(50);

        TableColumn<Dish, String> dishNameCol = new TableColumn<>("Pavadinimas");
        dishNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        dishNameCol.setPrefWidth(200);

        TableColumn<Dish, String> dishCategoryCol = new TableColumn<>("Kategorija");
        dishCategoryCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCategory().toString())
        );
        dishCategoryCol.setPrefWidth(120);

        TableColumn<Dish, Double> dishPriceCol = new TableColumn<>("Kaina");
        dishPriceCol.setCellValueFactory(new PropertyValueFactory<>("basePrice"));
        dishPriceCol.setPrefWidth(80);

        TableColumn<Dish, String> dishAvailableCol = new TableColumn<>("Prieinamas");
        dishAvailableCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getIsAvailable() ? "Taip" : "Ne")
        );
        dishAvailableCol.setPrefWidth(100);

        dishTable.getColumns().addAll(dishIdCol, dishNameCol, dishCategoryCol, dishPriceCol, dishAvailableCol);

        HBox dishButtonBox = new HBox(10);
        Button addDishButton = new Button("Pridėti patiekalą");
        addDishButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button editDishButton = new Button("Redaguoti");
        Button deleteDishButton = new Button("Ištrinti");
        deleteDishButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        dishButtonBox.getChildren().addAll(addDishButton, editDishButton, deleteDishButton);

        dishesBox.getChildren().addAll(dishFilterBox, dishTable, dishButtonBox);
        dishesTab.setContent(dishesBox);

        tabPane.getTabs().addAll(restaurantsTab, dishesTab);
        root.setCenter(tabPane);

        // Bottom: Logout button
        HBox bottomBox = new HBox(10);
        bottomBox.setPadding(new Insets(10));
        Button logoutButton = new Button("Atsijungti");
        bottomBox.getChildren().add(logoutButton);
        root.setBottom(bottomBox);

        // Button actions
        refreshRestButton.setOnAction(e -> loadRestaurants());

        addRestButton.setOnAction(e -> showInfo("Funkcija bus prieitama vėliau"));

        restaurantCombo.setOnAction(e -> {
            Restaurant selected = restaurantCombo.getSelectionModel().getSelectedItem();
            if (selected != null) {
                loadDishes(selected);
            }
        });

        addDishButton.setOnAction(e -> {
            if (restaurantCombo.getValue() == null) {
                showAlert("Pasirinkite restoraną!");
            } else {
                showAddDishDialog(restaurantCombo.getValue());
            }
        });

        editDishButton.setOnAction(e -> {
            Dish selected = dishTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditDishDialog(selected);
            } else {
                showAlert("Pasirinkite patiekalą!");
            }
        });

        deleteDishButton.setOnAction(e -> {
            Dish selected = dishTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteDish(selected);
            } else {
                showAlert("Pasirinkite patiekalą!");
            }
        });

        logoutButton.setOnAction(e -> {
            stage.close();
            loginWindow.show(new Stage());
        });

        // Load initial data
        loadRestaurants();

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.show();
    }

    private void loadRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findByOwner_Id(currentUser.getId());
        restaurantData.clear();
        restaurantData.addAll(restaurants);
    }

    private void loadDishes(Restaurant restaurant) {
        List<Dish> dishes = dishRepository.findByRestaurant(restaurant);
        dishData.clear();
        dishData.addAll(dishes);
    }

    private void showAddDishDialog(Restaurant restaurant) {
        Dialog<Dish> dialog = new Dialog<>();
        dialog.setTitle("Pridėti patiekalą");
        dialog.setHeaderText("Naujas patiekalas: " + restaurant.getName());

        ButtonType addButtonType = new ButtonType("Pridėti", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        TextArea descField = new TextArea();
        descField.setPrefRowCount(3);
        TextField priceField = new TextField();
        ComboBox<DishCategory> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(DishCategory.values());
        categoryCombo.setValue(DishCategory.MAIN_COURSE);
        CheckBox availableCheckbox = new CheckBox();
        availableCheckbox.setSelected(true);

        grid.add(new Label("Pavadinimas:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Aprašymas:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Kaina (€):"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Kategorija:"), 0, 3);
        grid.add(categoryCombo, 1, 3);
        grid.add(new Label("Prieinamas:"), 0, 4);
        grid.add(availableCheckbox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Button addBtn = (Button) dialog.getDialogPane().lookupButton(addButtonType);
        addBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String description = descField.getText().trim();
            String priceStr = priceField.getText().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                showAlert("Užpildykite privalomus laukus!");
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException ex) {
                showAlert("Neteisingas kainos formatas!");
                return;
            }

            Dish dish = new Dish();
            dish.setName(name);
            dish.setDescription(description);
            dish.setBasePrice(price);
            dish.setCategory(categoryCombo.getValue());
            dish.setIsAvailable(availableCheckbox.isSelected());
            dish.setRestaurant(restaurant);

            dishRepository.save(dish);
            loadDishes(restaurant);
            dialog.close();
            showInfo("Patiekalas pridėtas!");
        });

        dialog.showAndWait();
    }

    private void showEditDishDialog(Dish dish) {
        Dialog<Dish> dialog = new Dialog<>();
        dialog.setTitle("Redaguoti patiekalą");
        dialog.setHeaderText("Redaguoti: " + dish.getName());

        ButtonType saveButtonType = new ButtonType("Išsaugoti", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField(dish.getName());
        TextArea descField = new TextArea(dish.getDescription());
        descField.setPrefRowCount(3);
        TextField priceField = new TextField(String.valueOf(dish.getBasePrice()));
        CheckBox availableCheckbox = new CheckBox();
        availableCheckbox.setSelected(dish.getIsAvailable());

        grid.add(new Label("Pavadinimas:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Aprašymas:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Kaina (€):"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Prieinamas:"), 0, 3);
        grid.add(availableCheckbox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String priceStr = priceField.getText().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                showAlert("Užpildykite privalomus laukus!");
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException ex) {
                showAlert("Neteisingas kainos formatas!");
                return;
            }

            dish.setName(name);
            dish.setDescription(descField.getText().trim());
            dish.setBasePrice(price);
            dish.setIsAvailable(availableCheckbox.isSelected());

            dishRepository.save(dish);
            loadDishes(dish.getRestaurant());
            dialog.close();
            showInfo("Patiekalas atnaujintas!");
        });

        dialog.showAndWait();
    }

    private void deleteDish(Dish dish) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Patvirtinimas");
        alert.setHeaderText("Ištrinti patiekalą?");
        alert.setContentText("Ar tikrai norite ištrinti: " + dish.getName() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                dishRepository.delete(dish);
                loadDishes(dish.getRestaurant());
                showInfo("Patiekalas ištrintas!");
            }
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Įspėjimas");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informacija");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
