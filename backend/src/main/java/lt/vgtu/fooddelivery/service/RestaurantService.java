package lt.vgtu.fooddelivery.service;

import lt.vgtu.fooddelivery.model.*;
import lt.vgtu.fooddelivery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private RestaurantOwnerRepository restaurantOwnerRepository;

    @Autowired
    private DishRepository dishRepository;

    // ==================== RESTAURANT CRUD ====================

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public List<Restaurant> getActiveRestaurants() {
        return restaurantRepository.findByIsActiveTrue();
    }

    public Optional<Restaurant> getRestaurantById(Integer id) {
        return restaurantRepository.findById(id);
    }

    public List<Restaurant> getRestaurantsByType(RestaurantType type) {
        return restaurantRepository.findByRestaurantType(type);
    }

    public List<Restaurant> getRestaurantsByOwner(Integer ownerId) {
        return restaurantRepository.findByOwnerId(ownerId);
    }

    public List<Restaurant> searchRestaurants(String searchTerm) {
        return restaurantRepository.searchByName(searchTerm);
    }

    public List<Restaurant> getRestaurantsWithMinRating(Double minRating) {
        return restaurantRepository.findByRatingGreaterThanEqual(minRating);
    }

    // ==================== CREATE ====================

    public Restaurant createRestaurant(Integer ownerId, String name, String description,
            String address, String phoneNumber, String email,
            RestaurantType restaurantType, String openingTime,
            String closingTime) {
        // Verify owner exists
        RestaurantOwner owner = restaurantOwnerRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Restorano savininkas nerastas"));

        Restaurant restaurant = new Restaurant();
        restaurant.setOwner(owner);
        restaurant.setName(name);
        restaurant.setDescription(description);
        restaurant.setAddress(address);
        restaurant.setPhoneNumber(phoneNumber);
        restaurant.setEmail(email);
        restaurant.setRestaurantType(restaurantType);

        // Parse time strings if needed
        // restaurant.setOpeningTime(LocalTime.parse(openingTime));
        // restaurant.setClosingTime(LocalTime.parse(closingTime));

        restaurant.setRating(0.0);
        restaurant.setIsActive(true);
        restaurant.setCreatedAt(LocalDateTime.now());
        restaurant.setUpdatedAt(LocalDateTime.now());

        return restaurantRepository.save(restaurant);
    }

    // ==================== UPDATE ====================

    public Restaurant updateRestaurant(Integer id, String name, String description,
            String address, String phoneNumber, String email) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restoranas nerastas"));

        if (name != null)
            restaurant.setName(name);
        if (description != null)
            restaurant.setDescription(description);
        if (address != null)
            restaurant.setAddress(address);
        if (phoneNumber != null)
            restaurant.setPhoneNumber(phoneNumber);
        if (email != null)
            restaurant.setEmail(email);

        restaurant.setUpdatedAt(LocalDateTime.now());

        return restaurantRepository.save(restaurant);
    }

    public void updateRestaurantRating(Integer restaurantId, Double newRating) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restoranas nerastas"));

        restaurant.setRating(newRating);
        restaurant.setUpdatedAt(LocalDateTime.now());
        restaurantRepository.save(restaurant);
    }

    public void toggleRestaurantStatus(Integer id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restoranas nerastas"));

        restaurant.setIsActive(!restaurant.getIsActive());
        restaurant.setUpdatedAt(LocalDateTime.now());
        restaurantRepository.save(restaurant);
    }

    // ==================== DELETE ====================

    public void deleteRestaurant(Integer id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restoranas nerastas"));

        restaurant.setIsActive(false);
        restaurant.setUpdatedAt(LocalDateTime.now());
        restaurantRepository.save(restaurant);
    }

    public void permanentlyDeleteRestaurant(Integer id) {
        restaurantRepository.deleteById(id);
    }

    // ==================== STATISTICS ====================

    public long getTotalRestaurantsCount() {
        return restaurantRepository.count();
    }

    public long getActiveRestaurantsCount() {
        return restaurantRepository.findByIsActiveTrue().size();
    }

    public List<Restaurant> getTopRatedRestaurants(int limit) {
        List<Restaurant> allRestaurants = restaurantRepository.findAll();
        return allRestaurants.stream()
                .sorted((r1, r2) -> Double.compare(r2.getRating(), r1.getRating()))
                .limit(limit)
                .toList();
    }
}
