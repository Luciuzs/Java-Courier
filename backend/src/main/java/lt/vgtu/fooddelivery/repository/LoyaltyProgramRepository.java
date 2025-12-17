package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.LoyaltyProgram;
import lt.vgtu.fooddelivery.model.MembershipLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoyaltyProgramRepository extends JpaRepository<LoyaltyProgram, Integer> {

    // Find loyalty program by customer ID
    @Query("SELECT lp FROM LoyaltyProgram lp WHERE lp.customer.id = :customerId")
    Optional<LoyaltyProgram> findByCustomerId(@Param("customerId") Integer customerId);

    // Find by membership level
    List<LoyaltyProgram> findByMembershipLevel(MembershipLevel level);

    // Find customers with points greater than
    List<LoyaltyProgram> findByPointsBalanceGreaterThanEqual(Integer points);

    // Find top customers by total points earned
    @Query("SELECT lp FROM LoyaltyProgram lp ORDER BY lp.totalPointsEarned DESC")
    List<LoyaltyProgram> findTopCustomersByPoints();

    // Count customers by membership level
    @Query("SELECT COUNT(lp) FROM LoyaltyProgram lp WHERE lp.membershipLevel = :level")
    Long countByMembershipLevel(@Param("level") MembershipLevel level);
}
