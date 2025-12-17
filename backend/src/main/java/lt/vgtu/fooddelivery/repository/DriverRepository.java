package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Integer> {

    // Find by user ID (Driver inherits from User, so d.id IS the user id)
    Optional<Driver> findById(Integer userId);

    // Find available drivers
    List<Driver> findByIsAvailableTrue();

    // Find drivers by availability status
    List<Driver> findByIsAvailable(Boolean isAvailable);

    // Find top drivers by completed deliveries
    @Query("SELECT d FROM Driver d ORDER BY d.completedDeliveries DESC")
    List<Driver> findTopDriversByDeliveries();

    // Search drivers by name
    @Query("SELECT d FROM Driver d WHERE " +
            "LOWER(d.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Driver> searchByName(@Param("searchTerm") String searchTerm);

    // Find by vehicle type
    List<Driver> findByVehicleType(String vehicleType);

    // Find by license number
    Optional<Driver> findByLicenseNumber(String licenseNumber);
}
