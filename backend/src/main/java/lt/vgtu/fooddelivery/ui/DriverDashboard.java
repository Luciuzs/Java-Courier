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
public class DriverDashboard {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private LoginWindow loginWindow;

    private TableView<Order> availableOrdersTable;
    private TableView<Order> myOrdersTable;
    private ObservableList<Order> availableOrdersData;
    private ObservableList<Order> myOrdersData;
    private Driver currentDriver;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void show(Stage stage, User user) {
        // Find driver by user ID
        currentDriver = driverRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Driver profile not found"));

        stage.setTitle("Driver Dashboard - " + user.getUsername());

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Top: Title and Driver Info
        VBox topBox = new VBox(10);
        topBox.setPadding(new Insets(10));

        Label titleLabel = new Label("Driver Dashboard");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label infoLabel = new Label(String.format("Vairuotojas: %s %s | Atlikti pristatymai: %d | Statusas: %s",
                currentDriver.getFirstName(),
                currentDriver.getLastName(),
                currentDriver.getCompletedDeliveries(),
                currentDriver.getIsAvailable() ? "Prieinamas" : "Užsiėmęs"));
        infoLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2196F3;");

        CheckBox availabilityCheckbox = new CheckBox("Esu prieinamas užsakymams");
        availabilityCheckbox.setSelected(currentDriver.getIsAvailable());
        availabilityCheckbox.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        topBox.getChildren().addAll(titleLabel, infoLabel, availabilityCheckbox);
        root.setTop(topBox);

        // Center: TabPane with Available Orders and My Orders tabs
        TabPane tabPane = new TabPane();

        // Tab 1: Available Orders
        Tab availableTab = new Tab("Prieinami užsakymai");
        availableTab.setClosable(false);

        VBox availableBox = new VBox(10);
        availableBox.setPadding(new Insets(10));

        availableOrdersTable = new TableView<>();
        availableOrdersData = FXCollections.observableArrayList();
        availableOrdersTable.setItems(availableOrdersData);

        TableColumn<Order, Integer> availIdCol = new TableColumn<>("ID");
        availIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        availIdCol.setPrefWidth(50);

        TableColumn<Order, String> availRestCol = new TableColumn<>("Restoranas");
        availRestCol.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getRestaurant().getName()));
        availRestCol.setPrefWidth(180);

        TableColumn<Order, String> availAddressCol = new TableColumn<>("Pristatymo adresas");
        availAddressCol.setCellValueFactory(new PropertyValueFactory<>("deliveryAddress"));
        availAddressCol.setPrefWidth(250);

        TableColumn<Order, Double> availPriceCol = new TableColumn<>("Kaina");
        availPriceCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        availPriceCol.setPrefWidth(80);

        TableColumn<Order, String> availStatusCol = new TableColumn<>("Statusas");
        availStatusCol
                .setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus().toString()));
        availStatusCol.setPrefWidth(130);

        availableOrdersTable.getColumns().addAll(availIdCol, availRestCol, availAddressCol, availPriceCol,
                availStatusCol);

        HBox availButtonBox = new HBox(10);
        Button acceptButton = new Button("Priimti užsakymą");
        acceptButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button refreshAvailButton = new Button("Atnaujinti");
        availButtonBox.getChildren().addAll(acceptButton, refreshAvailButton);

        availableBox.getChildren().addAll(availableOrdersTable, availButtonBox);
        availableTab.setContent(availableBox);

        // Tab 2: My Orders
        Tab myOrdersTab = new Tab("Mano užsakymai");
        myOrdersTab.setClosable(false);

        VBox myOrdersBox = new VBox(10);
        myOrdersBox.setPadding(new Insets(10));

        myOrdersTable = new TableView<>();
        myOrdersData = FXCollections.observableArrayList();
        myOrdersTable.setItems(myOrdersData);

        TableColumn<Order, Integer> myIdCol = new TableColumn<>("ID");
        myIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        myIdCol.setPrefWidth(50);

        TableColumn<Order, String> myRestCol = new TableColumn<>("Restoranas");
        myRestCol.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getRestaurant().getName()));
        myRestCol.setPrefWidth(180);

        TableColumn<Order, String> myAddressCol = new TableColumn<>("Pristatymo adresas");
        myAddressCol.setCellValueFactory(new PropertyValueFactory<>("deliveryAddress"));
        myAddressCol.setPrefWidth(200);

        TableColumn<Order, String> myStatusCol = new TableColumn<>("Statusas");
        myStatusCol
                .setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus().toString()));
        myStatusCol.setPrefWidth(130);

        TableColumn<Order, String> myDateCol = new TableColumn<>("Data");
        myDateCol.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getOrderDate() != null ? cellData.getValue().getOrderDate().format(dateFormatter)
                        : ""));
        myDateCol.setPrefWidth(140);

        myOrdersTable.getColumns().addAll(myIdCol, myRestCol, myAddressCol, myStatusCol, myDateCol);

        HBox myButtonBox = new HBox(10);
        Button updateStatusButton = new Button("Atnaujinti statusą");
        updateStatusButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        Button completeButton = new Button("Užbaigti pristatymą");
        completeButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button refreshMyButton = new Button("Atnaujinti");
        myButtonBox.getChildren().addAll(updateStatusButton, completeButton, refreshMyButton);

        myOrdersBox.getChildren().addAll(myOrdersTable, myButtonBox);
        myOrdersTab.setContent(myOrdersBox);

        tabPane.getTabs().addAll(availableTab, myOrdersTab);
        root.setCenter(tabPane);

        // Bottom: Logout button
        HBox bottomBox = new HBox(10);
        bottomBox.setPadding(new Insets(10));
        Button logoutButton = new Button("Atsijungti");
        bottomBox.getChildren().add(logoutButton);
        root.setBottom(bottomBox);

        // Button actions
        availabilityCheckbox.setOnAction(e -> {
            currentDriver.setIsAvailable(availabilityCheckbox.isSelected());
            driverRepository.save(currentDriver);
            updateDriverInfo(infoLabel);
            if (currentDriver.getIsAvailable()) {
                loadAvailableOrders();
            } else {
                availableOrdersData.clear();
            }
        });

        refreshAvailButton.setOnAction(e -> loadAvailableOrders());

        acceptButton.setOnAction(e -> {
            Order selected = availableOrdersTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                acceptOrder(selected);
            } else {
                showAlert("Pasirinkite užsakymą!");
            }
        });

        refreshMyButton.setOnAction(e -> loadMyOrders());

        updateStatusButton.setOnAction(e -> {
            Order selected = myOrdersTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showUpdateStatusDialog(selected);
            } else {
                showAlert("Pasirinkite užsakymą!");
            }
        });

        completeButton.setOnAction(e -> {
            Order selected = myOrdersTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                completeOrder(selected);
            } else {
                showAlert("Pasirinkite užsakymą!");
            }
        });

        logoutButton.setOnAction(e -> {
            stage.close();
            loginWindow.show(new Stage());
        });

        // Load initial data
        if (currentDriver.getIsAvailable()) {
            loadAvailableOrders();
        }
        loadMyOrders();

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.show();
    }

    private void updateDriverInfo(Label infoLabel) {
        infoLabel.setText(String.format("Vairuotojas: %s %s | Atlikti pristatymai: %d | Statusas: %s",
                currentDriver.getFirstName(),
                currentDriver.getLastName(),
                currentDriver.getCompletedDeliveries(),
                currentDriver.getIsAvailable() ? "Prieinamas" : "Užsiėmęs"));
    }

    private void loadAvailableOrders() {
        List<Order> orders = orderRepository.findOrdersReadyForPickup();
        availableOrdersData.clear();
        availableOrdersData.addAll(orders);
    }

    private void loadMyOrders() {
        List<Order> orders = orderRepository.findByDriverId(currentDriver.getId());
        myOrdersData.clear();
        myOrdersData.addAll(orders);
    }

    private void acceptOrder(Order order) {
        try {
            order.assignDriver(currentDriver);
            order.updateStatus(OrderStatus.PICKED_UP);
            orderRepository.save(order);

            currentDriver.setIsAvailable(false);
            driverRepository.save(currentDriver);

            loadAvailableOrders();
            loadMyOrders();
            showInfo("Užsakymas priimtas!");
        } catch (Exception e) {
            showAlert("Klaida priimant užsakymą: " + e.getMessage());
        }
    }

    private void showUpdateStatusDialog(Order order) {
        ChoiceDialog<OrderStatus> dialog = new ChoiceDialog<>(order.getStatus(),
                OrderStatus.PICKED_UP, OrderStatus.IN_DELIVERY, OrderStatus.COMPLETED);
        dialog.setTitle("Atnaujinti statusą");
        dialog.setHeaderText("Pasirinkite naują statusą");
        dialog.setContentText("Statusas:");

        dialog.showAndWait().ifPresent(newStatus -> {
            order.updateStatus(newStatus);
            orderRepository.save(order);
            loadMyOrders();
            showInfo("Statusas atnaujintas!");
        });
    }

    private void completeOrder(Order order) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Patvirtinimas");
        confirm.setHeaderText("Užbaigti pristatymą?");
        confirm.setContentText("Ar tikrai užbaigėte šį pristatymą?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                order.updateStatus(OrderStatus.COMPLETED);
                orderRepository.save(order);

                currentDriver.setCompletedDeliveries(currentDriver.getCompletedDeliveries() + 1);
                currentDriver.setIsAvailable(true);
                driverRepository.save(currentDriver);

                loadMyOrders();
                loadAvailableOrders();
                showInfo("Pristatymas užbaigtas!");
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
