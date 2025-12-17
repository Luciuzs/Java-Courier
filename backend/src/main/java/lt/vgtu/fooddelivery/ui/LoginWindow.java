// language: java
package lt.vgtu.fooddelivery.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import lt.vgtu.fooddelivery.model.User;
import lt.vgtu.fooddelivery.model.UserRole;
import lt.vgtu.fooddelivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

@Component
public class LoginWindow {

    private final UserRepository userRepository;
    private final AdminDashboard adminDashboard;
    private final RestaurantOwnerDashboard restaurantOwnerDashboard;
    private final CustomerDashboard customerDashboard;
    private final DriverDashboard driverDashboard;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    public LoginWindow(UserRepository userRepository,
            @Lazy AdminDashboard adminDashboard,
            @Lazy RestaurantOwnerDashboard restaurantOwnerDashboard,
            @Lazy CustomerDashboard customerDashboard,
            @Lazy DriverDashboard driverDashboard) {
        this.userRepository = userRepository;
        this.adminDashboard = adminDashboard;
        this.restaurantOwnerDashboard = restaurantOwnerDashboard;
        this.customerDashboard = customerDashboard;
        this.driverDashboard = driverDashboard;
    }

    public void show(Stage stage) {
        stage.setTitle("Food Delivery System - Login");

        Label titleLabel = new Label("Food Delivery System");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Label subtitleLabel = new Label("Prisijungimas");
        subtitleLabel.setFont(Font.font("Arial", 16));

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        Label usernameLabel = new Label("Vartotojo vardas:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        Label passwordLabel = new Label("Slaptažodis:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Prisijungti");
        loginButton.setDefaultButton(true);
        loginButton.setPrefWidth(150);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: red;");

        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passwordLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(loginButton, 1, 2);
        grid.add(messageLabel, 1, 3);

        Label infoLabel = new Label(
                "Test accounts:\nAdmin: admin / admin123\nOwner: pizzaowner / owner123\nCustomer: customer1 / customer123\nDriver: driver1 / driver123");
        infoLabel.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(titleLabel, subtitleLabel, grid, infoLabel);

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Įveskite vartotojo vardą ir slaptažodį!");
                return;
            }

            Optional<User> userOpt = userRepository.findByUsername(username);

            if (userOpt.isEmpty()) {
                messageLabel.setText("Vartotojas nerastas!");
                return;
            }

            User user = userOpt.get();

            if (!passwordEncoder.matches(password, user.getPasswordHash())) {
                messageLabel.setText("Neteisingas slaptažodis!");
                return;
            }

            if (!user.getIsActive()) {
                messageLabel.setText("Paskyra neaktyvi!");
                return;
            }

            if (user.getRole() == UserRole.ADMIN) {
                adminDashboard.show(new Stage(), user);
                stage.close();
            } else if (user.getRole() == UserRole.RESTAURANT_OWNER) {
                restaurantOwnerDashboard.show(new Stage(), user);
                stage.close();
            } else if (user.getRole() == UserRole.CUSTOMER) {
                customerDashboard.show(new Stage(), user);
                stage.close();
            } else if (user.getRole() == UserRole.DRIVER) {
                driverDashboard.show(new Stage(), user);
                stage.close();
            } else {
                messageLabel.setText("Nežinomas vartotojo tipas!");
            }
        });

        Scene scene = new Scene(layout, 500, 400);
        stage.setScene(scene);
        stage.show();
    }
}
