package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "loyalty_programs")
public class LoyaltyProgram {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @OneToOne
    @JoinColumn(name = "customer_id", unique = true, nullable = false)
    private Customer customer;
    
    @Column(name = "points_balance")
    private Integer pointsBalance;
    
    @Column(name = "total_points_earned")
    private Integer totalPointsEarned;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "membership_level")
    private MembershipLevel membershipLevel;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public LoyaltyProgram() {
        this.pointsBalance = 0;
        this.totalPointsEarned = 0;
        this.membershipLevel = MembershipLevel.BRONZE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public LoyaltyProgram(Customer customer) {
        this();
        this.customer = customer;
    }
    
    public void addPoints(Integer amount) {
        this.pointsBalance += amount;
        this.totalPointsEarned += amount;
        upgradeMembership();
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean redeemPoints(Integer amount) {
        if (amount > pointsBalance) {
            return false;
        }
        this.pointsBalance -= amount;
        this.updatedAt = LocalDateTime.now();
        return true;
    }
    
    public Integer calculatePointsFromOrder(Double orderTotal) {
        return (int) Math.floor(orderTotal);
    }
    
    public void upgradeMembership() {
        this.membershipLevel = MembershipLevel.fromPoints(totalPointsEarned);
    }
    
    public double getDiscountMultiplier() {
        switch (membershipLevel) {
            case BRONZE: return 1.0;
            case SILVER: return 0.95;
            case GOLD: return 0.90;
            case PLATINUM: return 0.85;
            default: return 1.0;
        }
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    
    public Integer getPointsBalance() { return pointsBalance; }
    public void setPointsBalance(Integer pointsBalance) { this.pointsBalance = pointsBalance; }
    
    public Integer getTotalPointsEarned() { return totalPointsEarned; }
    public void setTotalPointsEarned(Integer totalPointsEarned) { this.totalPointsEarned = totalPointsEarned; }
    
    public MembershipLevel getMembershipLevel() { return membershipLevel; }
    public void setMembershipLevel(MembershipLevel membershipLevel) { this.membershipLevel = membershipLevel; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    @Override
    public String toString() {
        return "LoyaltyProgram{level=" + membershipLevel + ", points=" + pointsBalance + '}';
    }
}
