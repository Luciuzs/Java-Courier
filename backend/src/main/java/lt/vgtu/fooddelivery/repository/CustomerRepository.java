package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    // Find by user ID (Customer inherits from User, so c.id IS the user id)
    Optional<Customer> findById(Integer userId);

    // Find customers with loyalty points in range
    List<Customer> findByLoyaltyPointsBetween(Integer minPoints, Integer maxPoints);

    // Find customers by loyalty points greater than
    List<Customer> findByLoyaltyPointsGreaterThanEqual(Integer points);

    // Search customers by name
    @Query("SELECT c FROM Customer c WHERE " +
            "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Customer> searchByName(@Param("searchTerm") String searchTerm);

    // Find by full name
    Optional<Customer> findByFirstNameAndLastName(String firstName, String lastName);
}
