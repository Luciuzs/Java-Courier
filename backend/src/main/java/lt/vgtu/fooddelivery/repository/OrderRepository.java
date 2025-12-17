package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Order;
import lt.vgtu.fooddelivery.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // Basic queries
    List<Order> findByCustomer_Id(Integer customerId);

    List<Order> findByDriver_Id(Integer driverId);

    List<Order> findByRestaurant_Id(Integer restaurantId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCustomer_IdAndStatus(Integer customerId, OrderStatus status);

    // Alias methods for services (same as above but cleaner names)
    default List<Order> findByCustomerId(Integer customerId) {
        return findByCustomer_Id(customerId);
    }

    default List<Order> findByDriverId(Integer driverId) {
        return findByDriver_Id(driverId);
    }

    default List<Order> findByRestaurantId(Integer restaurantId) {
        return findByRestaurant_Id(restaurantId);
    }

    default List<Order> findPendingOrders() {
        return findByStatus(OrderStatus.PENDING);
    }

    default List<Order> findOrdersReadyForPickup() {
        return findByStatus(OrderStatus.PREPARING);
    }
}
