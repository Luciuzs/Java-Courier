package lt.vgtu.fooddelivery.service;

import lt.vgtu.fooddelivery.model.Dish;
import lt.vgtu.fooddelivery.model.DishCategory;
import lt.vgtu.fooddelivery.model.Restaurant;
import lt.vgtu.fooddelivery.repository.DishRepository;
import lt.vgtu.fooddelivery.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DishService {

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    // ==================== DISH CRUD ====================

    public List<Dish> getAllDishes() {
        return dishRepository.findAll();
    }

    public Optional<Dish> getDishById(Integer id) {
        return dishRepository.findById(id);
    }

    public List<Dish> getDishesByRestaurant(Integer restaurantId) {
        return dishRepository.findByRestaurantId(restaurantId);
    }

    public List<Dish> getAvailableDishesByRestaurant(Integer restaurantId) {
        return dishRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
    }

    public List<Dish> getDishesByCategory(DishCategory category) {
        return dishRepository.findByCategory(category);
    }

    public List<Dish> searchDishes(String searchTerm) {
        return dishRepository.searchByName(searchTerm);
    }

    public List<Dish> getDishesByPriceRange(Double minPrice, Double maxPrice) {
        return dishRepository.findByBasePriceBetween(minPrice, maxPrice);
    }

    // ==================== CREATE ====================

    public Dish createDish(Integer restaurantId, String name, String description,
            Double basePrice, DishCategory category, String ingredients,
            Integer preparationTime, String imageUrl) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restoranas nerastas"));

        Dish dish = new Dish();
        dish.setRestaurant(restaurant);
        dish.setName(name);
        dish.setDescription(description);
        dish.setBasePrice(basePrice);
        dish.setCategory(category);
        dish.setIngredients(ingredients);
        dish.setPreparationTime(preparationTime);
        dish.setImageUrl(imageUrl);
        dish.setIsAvailable(true);
        // Timestamps managed by JPA @PrePersist/@PreUpdate

        return dishRepository.save(dish);
    }

    // ==================== UPDATE ====================

    public Dish updateDish(Integer id, String name, String description, Double basePrice,
            String ingredients, Integer preparationTime) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patiekalas nerastas"));

        if (name != null)
            dish.setName(name);
        if (description != null)
            dish.setDescription(description);
        if (basePrice != null)
            dish.setBasePrice(basePrice);
        if (ingredients != null)
            dish.setIngredients(ingredients);
        if (preparationTime != null)
            dish.setPreparationTime(preparationTime);

        // Timestamp managed by JPA

        return dishRepository.save(dish);
    }

    public void updateDishPrice(Integer dishId, Double newPrice) {
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new RuntimeException("Patiekalas nerastas"));

        dish.setBasePrice(newPrice);
        // Timestamp managed by JPA
        dishRepository.save(dish);
    }

    public void toggleDishAvailability(Integer id) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patiekalas nerastas"));

        dish.setIsAvailable(!dish.getIsAvailable());
        // Timestamp managed by JPA
        dishRepository.save(dish);
    }

    public void setDishAvailability(Integer id, boolean isAvailable) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patiekalas nerastas"));

        dish.setIsAvailable(isAvailable);
        // Timestamp managed by JPA
        dishRepository.save(dish);
    }

    // ==================== DELETE ====================

    public void deleteDish(Integer id) {
        dishRepository.deleteById(id);
    }

    // ==================== STATISTICS ====================

    public long getAvailableDishesCount(Integer restaurantId) {
        return dishRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId).size();
    }

    public Double getAveragePriceForRestaurant(Integer restaurantId) {
        List<Dish> dishes = dishRepository.findByRestaurantId(restaurantId);
        if (dishes.isEmpty())
            return 0.0;

        return dishes.stream()
                .mapToDouble(Dish::getBasePrice)
                .average()
                .orElse(0.0);
    }
}
