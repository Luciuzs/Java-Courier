package lt.vgtu.fooddelivery.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import lt.vgtu.fooddelivery.FoodDeliverySystemApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class JavaFXApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        // Start Spring Boot in background
        springContext = new SpringApplicationBuilder(FoodDeliverySystemApplication.class)
                .headless(false)
                .run();
    }

    @Override
    public void start(Stage primaryStage) {
        // Show Login Window
        LoginWindow loginWindow = springContext.getBean(LoginWindow.class);
        loginWindow.show(primaryStage);
    }

    @Override
    public void stop() {
        springContext.close();
        Platform.exit();
    }
}