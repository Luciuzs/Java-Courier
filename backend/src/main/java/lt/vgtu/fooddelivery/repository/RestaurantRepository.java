package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Restaurant;
import lt.vgtu.fooddelivery.model.RestaurantOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {

    // Basic queries
    List<Restaurant> findByOwner(RestaurantOwner owner);

    List<Restaurant> findByOwner_Id(Integer ownerId);

    List<Restaurant> findByIsActive(boolean isActive);

    List<Restaurant> findByOwner_IdAndIsActive(Integer ownerId, boolean isActive);

    List<Restaurant> findByRestaurantType(lt.vgtu.fooddelivery.model.RestaurantType type);

    List<Restaurant> findByRatingGreaterThanEqual(Double rating);

    // Alias methods
    default List<Restaurant> findByIsActiveTrue() {
        return findByIsActive(true);
    }

    default List<Restaurant> findByOwnerId(Integer ownerId) {
        return findByOwner_Id(ownerId);
    }

    default List<Restaurant> searchByName(String searchTerm) {
        return findAll().stream()
                .filter(r -> r.getName() != null && r.getName().toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
    }
}