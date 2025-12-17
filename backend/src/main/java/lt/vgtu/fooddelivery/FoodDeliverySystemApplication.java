package lt.vgtu.fooddelivery;

import javafx.application.Application;
import lt.vgtu.fooddelivery.ui.JavaFXApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FoodDeliverySystemApplication {

    public static void main(String[] args) {
        // DO NOT call SpringApplication.run here.
        // Let JavaFXApplication.init() handle the Spring context startup.
        Application.launch(JavaFXApplication.class, args);
    }
}