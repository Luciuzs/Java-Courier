package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Kliento klasė - paveldi iš User
 * Realizuoja reikalavimus:
 * #7: Klientai mato restoranų sąrašus ir užsisako
 * #11: Klientai kuria paskyras per mobilią programėlę
 * #12: Klientai peržiūri savo užsakymus
 * #14: Lojalumo programa su bonus taškais
 */
@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {
    
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;
    
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "loyalty_points")
    private Integer loyaltyPoints;
    
    // Ryšys su užsakymais (One-to-Many)
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orderHistory;
    
    // Ryšys su lojalumo programa (One-to-One)
    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private LoyaltyProgram loyaltyProgram;
    
    // Konstruktoriai
    public Customer() {
        super();
        this.role = UserRole.CUSTOMER;
        this.loyaltyPoints = 0;
        this.orderHistory = new ArrayList<>();
    }
    
    public Customer(String username, String email, String password, 
                    String firstName, String lastName) {
        super(username, email, password);
        this.role = UserRole.CUSTOMER;
        this.firstName = firstName;
        this.lastName = lastName;
        this.loyaltyPoints = 0;
        this.orderHistory = new ArrayList<>();
    }
    
    @Override
    public String getPermissions() {
        return "BROWSE_RESTAURANTS,PLACE_ORDERS,VIEW_ORDER_HISTORY," +
               "ADD_REVIEWS,USE_LOYALTY_POINTS,MANAGE_OWN_PROFILE";
    }
    
    // Reikalavimas #7: Naršyti restoranų sąrašą
    public List<Restaurant> browseRestaurants() {
        // Logika gauti aktyvius restoranus
        return new ArrayList<>();
    }
    
    public List<Restaurant> searchRestaurants(String query, RestaurantType type) {
        // Ieškoti restoranų pagal pavadinimą ar tipą
        return new ArrayList<>();
    }
    
    // Reikalavimas #7: Užsisakyti maistą
    public Order placeOrder(Restaurant restaurant, List<OrderItem> items, 
                           String deliveryAddress) {
        Order order = new Order();
        order.setCustomer(this);
        order.setRestaurant(restaurant);
        order.setDeliveryAddress(deliveryAddress);
        order.setOrderItems(items);
        
        // Apskaičiuoti kainą su modifikatoriais (Reikalavimas #13)
        double total = calculateOrderTotal(items);
        order.setTotalPrice(total);
        
        // Pridėti užsakymą į istoriją
        this.orderHistory.add(order);
        
        return order;
    }
    
    private double calculateOrderTotal(List<OrderItem> items) {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }
    
    // Reikalavimas #12: Peržiūrėti užsakymų istoriją
    public List<Order> viewOrderHistory() {
        return new ArrayList<>(this.orderHistory);
    }
    
    public List<Order> viewOrderHistory(OrderStatus status) {
        List<Order> filtered = new ArrayList<>();
        for (Order order : orderHistory) {
            if (order.getStatus() == status) {
                filtered.add(order);
            }
        }
        return filtered;
    }
    
    // Reikalavimas #10: Palikti atsiliepimus
    public Review addReview(Order order, Restaurant restaurant, 
                           int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Įvertinimas turi būti 1-5");
        }
        
        Review review = new Review();
        review.setReviewer(this);
        review.setRestaurant(restaurant);
        review.setOrder(order);
        review.setRating(rating);
        review.setComment(comment);
        
        return review;
    }
    
    public Review addDriverReview(Order order, Driver driver, 
                                 int rating, String comment) {
        Review review = new Review();
        review.setReviewer(this);
        review.setReviewee(driver);
        review.setOrder(order);
        review.setRating(rating);
        review.setComment(comment);
        
        return review;
    }
    
    // Reikalavimas #14: Lojalumo programa - bonus taškai
    
    /**
     * Naudoti lojalumo taškus užsakyme
     */
    public void useLoyaltyPoints(Order order, int pointsToUse) {
        if (pointsToUse > this.loyaltyPoints) {
            throw new IllegalArgumentException("Nepakankamai taškų");
        }
        
        // 1 taškas = 0.01 EUR nuolaida
        double discount = pointsToUse * 0.01;
        double newTotal = order.getTotalPrice() - discount;
        
        order.setTotalPrice(newTotal);
        order.setLoyaltyPointsUsed(pointsToUse);
        
        this.loyaltyPoints -= pointsToUse;
        
        // Atnaujinti lojalumo programą
        if (loyaltyProgram != null) {
            loyaltyProgram.redeemPoints(pointsToUse);
        }
    }
    
    /**
     * Uždirbti taškus už užsakymą
     * 1 EUR = 1 taškas
     */
    public void earnLoyaltyPoints(Order order) {
        int pointsEarned = (int) Math.floor(order.getTotalPrice());
        this.loyaltyPoints += pointsEarned;
        
        if (loyaltyProgram != null) {
            loyaltyProgram.addPoints(pointsEarned);
        }
    }
    
    // Reikalavimas #11: Redaguoti savo informaciją
    public void editProfile(String firstName, String lastName, 
                           String address, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.update();
    }
    
    // Reikalavimas #9: Susirašinėjimas
    public Message sendMessage(Order order, String content) {
        Message message = new Message();
        message.setOrder(order);
        message.setSender(this);
        message.setContent(content);
        return message;
    }
    
    // Getters and Setters
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public Integer getLoyaltyPoints() {
        return loyaltyPoints;
    }
    
    public void setLoyaltyPoints(Integer loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }
    
    public List<Order> getOrderHistory() {
        return orderHistory;
    }
    
    public void setOrderHistory(List<Order> orderHistory) {
        this.orderHistory = orderHistory;
    }
    
    public void addOrder(Order order) {
        this.orderHistory.add(order);
    }
    
    public LoyaltyProgram getLoyaltyProgram() {
        return loyaltyProgram;
    }
    
    public void setLoyaltyProgram(LoyaltyProgram loyaltyProgram) {
        this.loyaltyProgram = loyaltyProgram;
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", name='" + getFullName() + '\'' +
                ", loyaltyPoints=" + loyaltyPoints +
                ", isActive=" + isActive +
                '}';
    }
}
