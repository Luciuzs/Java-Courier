package lt.vgtu.fooddelivery.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lt.vgtu.fooddelivery.model.*;
import lt.vgtu.fooddelivery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class CustomerDashboard {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private LoginWindow loginWindow;

    private TableView<Restaurant> restaurantTable;
    private TableView<Order> orderTable;
    private ObservableList<Restaurant> restaurantData;
    private ObservableList<Order> orderData;
    private Customer currentCustomer;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void show(Stage stage, User user) {
        // Find customer by user ID (Customer extends User, same ID)
        currentCustomer = customerRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Customer profile not found"));

        stage.setTitle("Customer Dashboard - " + user.getUsername());

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Top: Title and Customer Info
        VBox topBox = new VBox(10);
        topBox.setPadding(new Insets(10));

        Label titleLabel = new Label("Customer Dashboard");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label infoLabel = new Label(String.format("Sveiki, %s %s | Lojalumo taškai: %d",
                currentCustomer.getFirstName(),
                currentCustomer.getLastName(),
                currentCustomer.getLoyaltyPoints()));
        infoLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2196F3;");

        topBox.getChildren().addAll(titleLabel, infoLabel);
        root.setTop(topBox);

        // Center: TabPane with Restaurants and Orders tabs
        TabPane tabPane = new TabPane();

        // Tab 1: Browse Restaurants
        Tab restaurantsTab = new Tab("Restoranai");
        restaurantsTab.setClosable(false);

        VBox restaurantsBox = new VBox(10);
        restaurantsBox.setPadding(new Insets(10));

        restaurantTable = new TableView<>();
        restaurantData = FXCollections.observableArrayList();
        restaurantTable.setItems(restaurantData);

        TableColumn<Restaurant, String> nameCol = new TableColumn<>("Pavadinimas");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Restaurant, String> typeCol = new TableColumn<>("Tipas");
        typeCol.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getRestaurantType().toString()));
        typeCol.setPrefWidth(150);

        TableColumn<Restaurant, String> addressCol = new TableColumn<>("Adresas");
        addressCol.setCellValueFactory(cellData -> {
            String address = cellData.getValue().getAddress();
            return new SimpleStringProperty(address != null ? address : "");
        });
        addressCol.setPrefWidth(250);

        TableColumn<Restaurant, Double> ratingCol = new TableColumn<>("Reitingas");
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        ratingCol.setPrefWidth(100);

        restaurantTable.getColumns().addAll(nameCol, typeCol, addressCol, ratingCol);

        HBox restButtonBox = new HBox(10);
        Button viewMenuButton = new Button("Peržiūrėti meniu");
        viewMenuButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button refreshRestButton = new Button("Atnaujinti");
        restButtonBox.getChildren().addAll(viewMenuButton, refreshRestButton);

        restaurantsBox.getChildren().addAll(restaurantTable, restButtonBox);
        restaurantsTab.setContent(restaurantsBox);

        // Tab 2: My Orders
        Tab ordersTab = new Tab("Mano užsakymai");
        ordersTab.setClosable(false);

        VBox ordersBox = new VBox(10);
        ordersBox.setPadding(new Insets(10));

        orderTable = new TableView<>();
        orderData = FXCollections.observableArrayList();
        orderTable.setItems(orderData);

        TableColumn<Order, Integer> orderIdCol = new TableColumn<>("ID");
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        orderIdCol.setPrefWidth(50);

        TableColumn<Order, String> orderRestCol = new TableColumn<>("Restoranas");
        orderRestCol.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getRestaurant().getName()));
        orderRestCol.setPrefWidth(180);

        TableColumn<Order, Double> orderPriceCol = new TableColumn<>("Kaina");
        orderPriceCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        orderPriceCol.setPrefWidth(80);

        TableColumn<Order, String> orderStatusCol = new TableColumn<>("Statusas");
        orderStatusCol
                .setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus().toString()));
        orderStatusCol.setPrefWidth(130);

        TableColumn<Order, String> orderDateCol = new TableColumn<>("Data");
        orderDateCol.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getOrderDate() != null ? cellData.getValue().getOrderDate().format(dateFormatter)
                        : ""));
        orderDateCol.setPrefWidth(140);

        orderTable.getColumns().addAll(orderIdCol, orderRestCol, orderPriceCol, orderStatusCol, orderDateCol);

        HBox orderButtonBox = new HBox(10);
        Button viewOrderButton = new Button("Peržiūrėti užsakymą");
        Button refreshOrdersButton = new Button("Atnaujinti");
        orderButtonBox.getChildren().addAll(viewOrderButton, refreshOrdersButton);

        ordersBox.getChildren().addAll(orderTable, orderButtonBox);
        ordersTab.setContent(ordersBox);

        tabPane.getTabs().addAll(restaurantsTab, ordersTab);
        root.setCenter(tabPane);

        // Bottom: Logout button
        HBox bottomBox = new HBox(10);
        bottomBox.setPadding(new Insets(10));
        Button logoutButton = new Button("Atsijungti");
        bottomBox.getChildren().add(logoutButton);
        root.setBottom(bottomBox);

        // Button actions
        refreshRestButton.setOnAction(e -> loadRestaurants());

        viewMenuButton.setOnAction(e -> {
            Restaurant selected = restaurantTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showInfo("Meniu peržiūra bus prieinamas vėliau");
            } else {
                showAlert("Pasirinkite restoraną!");
            }
        });

        refreshOrdersButton.setOnAction(e -> loadOrders());

        viewOrderButton.setOnAction(e -> {
            Order selected = orderTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showInfo("Užsakymo detalės: " + selected.getStatusDescription());
            } else {
                showAlert("Pasirinkite užsakymą!");
            }
        });

        logoutButton.setOnAction(e -> {
            stage.close();
            loginWindow.show(new Stage());
        });

        // Load initial data
        loadRestaurants();
        loadOrders();

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.show();
    }

    private void loadRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findByIsActiveTrue();
        restaurantData.clear();
        restaurantData.addAll(restaurants);
    }

    private void loadOrders() {
        List<Order> orders = orderRepository.findByCustomerId(currentCustomer.getId());
        orderData.clear();
        orderData.addAll(orders);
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
