package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {

        // Find all messages for an order
        @Query("SELECT m FROM Message m WHERE m.order.id = :orderId ORDER BY m.timestamp ASC")
        List<Message> findByOrderId(@Param("orderId") Integer orderId);

        // Find unread messages for a specific user (Customer/Driver/RestaurantOwner
        // extend User directly)
        @Query("SELECT m FROM Message m WHERE m.order.id IN " +
                        "(SELECT o.id FROM Order o WHERE o.customer.id = :userId OR " +
                        "o.restaurant.owner.id = :userId OR o.driver.id = :userId) " +
                        "AND m.isRead = false AND m.sender.id != :userId " +
                        "ORDER BY m.timestamp DESC")
        List<Message> findUnreadMessagesForUser(@Param("userId") Integer userId);

        // Find messages sent by a user
        @Query("SELECT m FROM Message m WHERE m.sender.id = :senderId ORDER BY m.timestamp DESC")
        List<Message> findBySenderId(@Param("senderId") Integer senderId);

        // Mark all messages in an order as read
        @Modifying
        @Query("UPDATE Message m SET m.isRead = true WHERE m.order.id = :orderId AND m.sender.id != :userId")
        void markOrderMessagesAsRead(@Param("orderId") Integer orderId, @Param("userId") Integer userId);

        // Count unread messages for user (Customer/Driver/RestaurantOwner extend User
        // directly)
        @Query("SELECT COUNT(m) FROM Message m WHERE m.order.id IN " +
                        "(SELECT o.id FROM Order o WHERE o.customer.id = :userId OR " +
                        "o.restaurant.owner.id = :userId OR o.driver.id = :userId) " +
                        "AND m.isRead = false AND m.sender.id != :userId")
        Long countUnreadForUser(@Param("userId") Integer userId);
}
