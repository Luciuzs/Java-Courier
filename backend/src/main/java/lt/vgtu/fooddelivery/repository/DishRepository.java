package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Dish;
import lt.vgtu.fooddelivery.model.DishCategory;
import lt.vgtu.fooddelivery.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DishRepository extends JpaRepository<Dish, Integer> {

    // Basic queries
    List<Dish> findByRestaurant(Restaurant restaurant);

    List<Dish> findByRestaurant_Id(Integer restaurantId);

    List<Dish> findByCategory(DishCategory category);

    List<Dish> findByIsAvailable(boolean isAvailable);

    List<Dish> findByRestaurantAndIsAvailable(Restaurant restaurant, boolean isAvailable);

    List<Dish> findByBasePriceBetween(Double minPrice, Double maxPrice);

    // Alias methods
    default List<Dish> findByRestaurantId(Integer restaurantId) {
        return findByRestaurant_Id(restaurantId);
    }

    default List<Dish> findByRestaurantIdAndIsAvailableTrue(Integer restaurantId) {
        return findAll().stream()
                .filter(d -> d.getRestaurant().getId().equals(restaurantId) && d.getIsAvailable())
                .collect(java.util.stream.Collectors.toList());
    }

    default List<Dish> searchByName(String searchTerm) {
        return findAll().stream()
                .filter(d -> d.getName() != null && d.getName().toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
    }
}