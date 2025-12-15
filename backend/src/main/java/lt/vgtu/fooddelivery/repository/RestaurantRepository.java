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
}