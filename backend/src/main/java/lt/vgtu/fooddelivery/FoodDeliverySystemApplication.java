package lt.vgtu.fooddelivery;

import javafx.application.Application;
import lt.vgtu.fooddelivery.ui.JavaFXApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FoodDeliverySystemApplication {

    public static void main(String[] args) {
        // Initialize Spring context first, then launch JavaFX
        SpringApplication.run(FoodDeliverySystemApplication.class, args);
        Application.launch(JavaFXApplication.class, args);
    }
}
