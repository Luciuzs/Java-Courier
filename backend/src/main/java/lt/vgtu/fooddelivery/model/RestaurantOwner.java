package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurant_owners")
@PrimaryKeyJoinColumn(name = "user_id")
public class RestaurantOwner extends User {
    
    @Column(name = "business_license", length = 100)
    private String businessLicense;
    
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    private List<Restaurant> restaurants;
    
    public RestaurantOwner() {
        super();
        this.role = UserRole.RESTAURANT_OWNER;
        this.restaurants = new ArrayList<>();
    }
    
    public RestaurantOwner(String username, String email, String password) {
        super(username, email, password);
        this.role = UserRole.RESTAURANT_OWNER;
        this.restaurants = new ArrayList<>();
    }
    
    @Override
    public String getPermissions() {
        return "MANAGE_OWN_RESTAURANT,MANAGE_DISHES,VIEW_ORDERS," +
               "UPDATE_ORDER_STATUS,VIEW_MESSAGES,SEND_MESSAGES";
    }
    
    public void addRestaurant(Restaurant restaurant) {
        restaurant.setOwner(this);
        this.restaurants.add(restaurant);
    }
    
    public void manageDishes() {
        // Patiekalų valdymas
    }
    
    public List<Order> viewOrders() {
        List<Order> allOrders = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            allOrders.addAll(restaurant.getOrders());
        }
        return allOrders;
    }
    
    public void updateOrderStatus(Integer orderId, OrderStatus status) {
        // Užsakymo statuso keitimas
    }
    
    public void respondToReviews() {
        // Atsakymai į atsiliepimus
    }
    
    // Getters and Setters
    public String getBusinessLicense() { return businessLicense; }
    public void setBusinessLicense(String businessLicense) { this.businessLicense = businessLicense; }
    
    public List<Restaurant> getRestaurants() { return restaurants; }
    public void setRestaurants(List<Restaurant> restaurants) { this.restaurants = restaurants; }
    
    @Override
    public String toString() {
        return "RestaurantOwner{id=" + id + ", username='" + username + "', restaurants=" + restaurants.size() + '}';
    }
}
