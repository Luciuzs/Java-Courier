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
}