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
import lt.vgtu.fooddelivery.model.*;
import lt.vgtu.fooddelivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class AdminDashboard {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginWindow loginWindow;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private TableView<User> userTable;
    private ObservableList<User> userData;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void show(Stage stage, User currentUser) {
        stage.setTitle("Admin Dashboard - " + currentUser.getUsername());

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Top: Title and filters
        VBox topBox = new VBox(10);
        topBox.setPadding(new Insets(10));

        Label titleLabel = new Label("Vartotojų valdymas");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Filter controls
        HBox filterBox = new HBox(10);
        filterBox.setStyle("-fx-padding: 10px; -fx-background-color: #f0f0f0;");

        Label filterLabel = new Label("Filtruoti:");
        ComboBox<String> roleFilter = new ComboBox<>();
        roleFilter.getItems().addAll("Visi", "ADMIN", "RESTAURANT_OWNER", "CUSTOMER", "DRIVER");
        roleFilter.setValue("Visi");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Visi", "Aktyvūs", "Neaktyvūs");
        statusFilter.setValue("Visi");

        TextField searchField = new TextField();
        searchField.setPromptText("Ieškoti pagal vardą arba email...");
        searchField.setPrefWidth(250);

        Button searchButton = new Button("Ieškoti");
        Button resetButton = new Button("Atstatyti");

        filterBox.getChildren().addAll(
                filterLabel,
                new Label("Rolė:"), roleFilter,
                new Label("Statusas:"), statusFilter,
                searchField, searchButton, resetButton
        );

        topBox.getChildren().addAll(titleLabel, filterBox);
        root.setTop(topBox);

        // Center: TableView
        userTable = new TableView<>();
        userData = FXCollections.observableArrayList();
        userTable.setItems(userData);

        // Define columns
        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        usernameCol.setPrefWidth(120);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(180);

        TableColumn<User, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneCol.setPrefWidth(120);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getRole().toString())
        );
        roleCol.setPrefWidth(150);

        TableColumn<User, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getIsActive() ? "Aktyvus" : "Neaktyvus")
        );
        statusCol.setPrefWidth(100);

        TableColumn<User, String> registeredCol = new TableColumn<>("Registered");
        registeredCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getRegistrationDate() != null ?
                                cellData.getValue().getRegistrationDate().format(dateFormatter) : ""
                )
        );
        registeredCol.setPrefWidth(140);

        userTable.getColumns().addAll(idCol, usernameCol, emailCol, phoneCol, roleCol, statusCol, registeredCol);

        root.setCenter(userTable);

        // Bottom: Action buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10));

        Button addButton = new Button("Pridėti vartotoją");
        addButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button editButton = new Button("Redaguoti");
        editButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        Button deleteButton = new Button("Ištrinti");
        deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        Button refreshButton = new Button("Atnaujinti");

        Button logoutButton = new Button("Atsijungti");

        buttonBox.getChildren().addAll(
                addButton, editButton, deleteButton, refreshButton,
                new Label("    "), logoutButton
        );

        root.setBottom(buttonBox);

        // Button actions
        searchButton.setOnAction(e -> filterUsers(
                roleFilter.getValue(),
                statusFilter.getValue(),
                searchField.getText()
        ));

        resetButton.setOnAction(e -> {
            roleFilter.setValue("Visi");
            statusFilter.setValue("Visi");
            searchField.clear();
            loadAllUsers();
        });

        addButton.setOnAction(e -> showAddUserDialog());

        editButton.setOnAction(e -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditUserDialog(selected);
            } else {
                showAlert("Pasirinkite vartotoją redagavimui!");
            }
        });

        deleteButton.setOnAction(e -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteUser(selected);
            } else {
                showAlert("Pasirinkite vartotoją ištrynimui!");
            }
        });

        refreshButton.setOnAction(e -> loadAllUsers());

        logoutButton.setOnAction(e -> {
            stage.close();
            // Reopen login window
            loginWindow.show(new Stage());
        });

        // Load initial data
        loadAllUsers();

        Scene scene = new Scene(root, 1000, 600);
        stage.setScene(scene);
        stage.show();
    }

    private void loadAllUsers() {
        List<User> users = userRepository.findAll();
        userData.clear();
        userData.addAll(users);
    }

    private void filterUsers(String role, String status, String search) {
        List<User> users;

        // Filter by role
        if (!role.equals("Visi")) {
            UserRole userRole = UserRole.valueOf(role);
            users = userRepository.findByRole(userRole);
        } else {
            users = userRepository.findAll();
        }

        // Filter by status
        if (status.equals("Aktyvūs")) {
            users = users.stream().filter(User::getIsActive).toList();
        } else if (status.equals("Neaktyvūs")) {
            users = users.stream().filter(u -> !u.getIsActive()).toList();
        }

        // Filter by search text
        if (!search.isEmpty()) {
            String searchLower = search.toLowerCase();
            users = users.stream()
                    .filter(u ->
                            u.getUsername().toLowerCase().contains(searchLower) ||
                                    (u.getEmail() != null && u.getEmail().toLowerCase().contains(searchLower))
                    )
                    .toList();
        }

        userData.clear();
        userData.addAll(users);
    }

    private void showAddUserDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Pridėti naują vartotoją");
        dialog.setHeaderText("Įveskite vartotojo duomenis");

        ButtonType addButtonType = new ButtonType("Pridėti", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        PasswordField passwordField = new PasswordField();
        ComboBox<UserRole> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(UserRole.values());
        roleCombo.setValue(UserRole.CUSTOMER);

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Password:"), 0, 3);
        grid.add(passwordField, 1, 3);
        grid.add(new Label("Role:"), 0, 4);
        grid.add(roleCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                // This will be handled below
                return null;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            // Create will be handled by button action
        });

        // Get the add button and add validation
        Button addBtn = (Button) dialog.getDialogPane().lookupButton(addButtonType);
        addBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();
            UserRole role = roleCombo.getValue();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showAlert("Užpildykite visus privalomus laukus!");
                return;
            }

            if (userRepository.existsByUsername(username)) {
                showAlert("Vartotojas su tokiu username jau egzistuoja!");
                return;
            }

            // Create user based on role
            User newUser;
            switch (role) {
                case ADMIN:
                    newUser = new Administrator(username, email, passwordEncoder.encode(password));
                    break;
                case RESTAURANT_OWNER:
                    newUser = new RestaurantOwner(username, email, passwordEncoder.encode(password));
                    break;
                case DRIVER:
                    Driver driver = new Driver();
                    driver.setUsername(username);
                    driver.setEmail(email);
                    driver.setPasswordHash(passwordEncoder.encode(password));
                    driver.setFirstName(username);
                    driver.setLastName("");
                    newUser = driver;
                    break;
                case CUSTOMER:
                default:
                    Customer customer = new Customer();
                    customer.setUsername(username);
                    customer.setEmail(email);
                    customer.setPasswordHash(passwordEncoder.encode(password));
                    customer.setFirstName(username);
                    customer.setLastName("");
                    newUser = customer;
                    break;
            }
            newUser.setPhoneNumber(phone);
            newUser.setIsActive(true);

            userRepository.save(newUser);
            loadAllUsers();
            dialog.close();
            showInfo("Vartotojas sėkmingai sukurtas!");
        });
    }

    private void showEditUserDialog(User user) {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Redaguoti vartotoją");
        dialog.setHeaderText("Redaguoti: " + user.getUsername());

        ButtonType saveButtonType = new ButtonType("Išsaugoti", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField emailField = new TextField(user.getEmail());
        TextField phoneField = new TextField(user.getPhoneNumber());
        CheckBox activeCheckbox = new CheckBox();
        activeCheckbox.setSelected(user.getIsActive());

        grid.add(new Label("Email:"), 0, 0);
        grid.add(emailField, 1, 0);
        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("Active:"), 0, 2);
        grid.add(activeCheckbox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveBtn.setOnAction(e -> {
            user.setEmail(emailField.getText().trim());
            user.setPhoneNumber(phoneField.getText().trim());
            user.setIsActive(activeCheckbox.isSelected());

            userRepository.save(user);
            loadAllUsers();
            dialog.close();
            showInfo("Vartotojas atnauj intas!");
        });

        dialog.showAndWait();
    }

    private void deleteUser(User user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Patvirtinimas");
        alert.setHeaderText("Ištrinti vartotoją?");
        alert.setContentText("Ar tikrai norite ištrinti vartotoją: " + user.getUsername() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                userRepository.delete(user);
                loadAllUsers();
                showInfo("Vartotojas ištrintas!");
            }
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Įspėjimas");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informacija");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
