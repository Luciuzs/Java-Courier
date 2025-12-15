package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.RestaurantOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantOwnerRepository extends JpaRepository<RestaurantOwner, Integer> {

    // Basic queries
    List<RestaurantOwner> findByIsActive(boolean isActive);
}