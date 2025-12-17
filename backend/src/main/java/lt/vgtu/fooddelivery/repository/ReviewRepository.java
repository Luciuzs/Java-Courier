package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    // Find reviews for a restaurant
    @Query("SELECT r FROM Review r WHERE r.restaurant.id = :restaurantId ORDER BY r.reviewDate DESC")
    List<Review> findByRestaurantId(@Param("restaurantId") Integer restaurantId);

    // Find reviews by a specific customer
    @Query("SELECT r FROM Review r WHERE r.reviewer.id = :reviewerId ORDER BY r.reviewDate DESC")
    List<Review> findByReviewerId(@Param("reviewerId") Integer reviewerId);

    // Find review for a specific order
    Optional<Review> findByOrderId(Integer orderId);

    // Calculate average rating for restaurant
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.id = :restaurantId")
    Double calculateAverageRatingForRestaurant(@Param("restaurantId") Integer restaurantId);

    // Find reviews by rating
    List<Review> findByRating(Integer rating);

    // Find reviews with rating greater than or equal
    @Query("SELECT r FROM Review r WHERE r.restaurant.id = :restaurantId AND r.rating >= :minRating ORDER BY r.reviewDate DESC")
    List<Review> findByRestaurantAndMinRating(@Param("restaurantId") Integer restaurantId,
            @Param("minRating") Integer minRating);

    // Check if customer has reviewed an order
    boolean existsByOrderIdAndReviewerId(Integer orderId, Integer reviewerId);
}
