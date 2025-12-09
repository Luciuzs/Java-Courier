package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Restorano klasė
 * Realizuoja reikalavimus:
 * #5: Restoranai kelia patiekalus ir priima užsakymus
 * #6: Restoranai mato susirašinėjimą
 */
@Entity
@Table(name = "restaurants")
public class Restaurant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    
    @Column(length = 100)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "restaurant_type", nullable = false)
    private RestaurantType restaurantType;
    
    @Column(name = "opening_time")
    private LocalTime openingTime;
    
    @Column(name = "closing_time")
    private LocalTime closingTime;
    
    @Column(precision = 3, scale = 2)
    private Double rating;
    
    @Column(name = "is_active")
    private Boolean isActive;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private RestaurantOwner owner;
    
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Dish> dishes;
    
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL)
    private List<Review> reviews;
    
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL)
    private List<Order> orders;
    
    // Konstruktoriai
    public Restaurant() {
        this.rating = 0.0;
        this.isActive = true;
        this.dishes = new ArrayList<>();
        this.reviews = new ArrayList<>();
        this.orders = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Restaurant(String name, String address, RestaurantOwner owner) {
        this();
        this.name = name;
        this.address = address;
        this.owner = owner;
    }
    
    // CRUD metodai
    
    public void create() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void update() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public void delete() {
        this.isActive = false;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Reikalavimas #5: Patiekalų valdymas
    
    /**
     * Pridėti naują patiekalą
     */
    public void addDish(Dish dish) {
        dish.setRestaurant(this);
        this.dishes.add(dish);
    }
    
    /**
     * Pašalinti patiekalą
     */
    public void removeDish(Integer dishId) {
        dishes.removeIf(d -> d.getId().equals(dishId));
    }
    
    /**
     * Atnaujinti patiekalą
     */
    public void updateDish(Dish dish) {
        for (int i = 0; i < dishes.size(); i++) {
            if (dishes.get(i).getId().equals(dish.getId())) {
                dishes.set(i, dish);
                break;
            }
        }
    }
    
    /**
     * Gauti visus patiekalus
     */
    public List<Dish> getDishes() {
        return new ArrayList<>(dishes);
    }
    
    /**
     * Gauti tik prieinamus patiekalus
     */
    public List<Dish> getAvailableDishes() {
        List<Dish> available = new ArrayList<>();
        for (Dish dish : dishes) {
            if (dish.getIsAvailable()) {
                available.add(dish);
            }
        }
        return available;
    }
    
    // Reikalavimas #5: Užsakymų valdymas
    
    /**
     * Priimti užsakymą - keisti statusą
     */
    public void acceptOrder(Order order) {
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CONFIRMED);
            order.update();
        }
    }
    
    /**
     * Pradėti ruošti užsakymą
     */
    public void startPreparing(Order order) {
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            order.setStatus(OrderStatus.PREPARING);
            order.update();
        }
    }
    
    /**
     * Pažymėti kad užsakymas paruoštas
     */
    public void markReady(Order order) {
        if (order.getStatus() == OrderStatus.PREPARING) {
            order.setStatus(OrderStatus.READY_FOR_PICKUP);
            order.update();
        }
    }
    
    /**
     * Reikalavimas #5: Negali keisti jei vairuotojas priskirtas
     */
    public boolean canModifyOrder(Order order) {
        return order.getDriver() == null || 
               order.getStatus() == OrderStatus.PENDING ||
               order.getStatus() == OrderStatus.CONFIRMED;
    }
    
    /**
     * Reikalavimas #5: Išimti patiekalą iš užsakymo
     * Perskaičiuoja kainą
     */
    public void removeItemFromOrder(Order order, Integer itemId) {
        if (!canModifyOrder(order)) {
            throw new IllegalStateException("Negalima keisti užsakymo - vairuotojas jau priskirtas");
        }
        
        order.removeItem(itemId);
        order.calculateTotal();
        order.update();
    }
    
    // Reikalavimas #6: Susirašinėjimas (tik skaitymas ir rašymas)
    
    /**
     * Gauti užsakymo susirašinėjimus
     */
    public List<Message> getOrderMessages(Order order) {
        return order.getMessages();
    }
    
    /**
     * Rašyti žinutę
     */
    public Message sendMessage(Order order, User sender, String content) {
        Message message = new Message();
        message.setOrder(order);
        message.setSender(sender);
        message.setContent(content);
        return message;
    }
    
    // Vertinimas
    
    /**
     * Apskaičiuoti vidutinį įvertinimą iš atsiliepimų
     */
    public double calculateAverageRating() {
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }
        
        int sum = 0;
        for (Review review : reviews) {
            sum += review.getRating();
        }
        
        this.rating = (double) sum / reviews.size();
        return this.rating;
    }
    
    /**
     * Pridėti atsiliepimą
     */
    public void addReview(Review review) {
        this.reviews.add(review);
        calculateAverageRating();
    }
    
    // Darbo laikas
    
    /**
     * Patikrinti ar restoranas atidarytas
     */
    public boolean isOpen() {
        if (!isActive || openingTime == null || closingTime == null) {
            return false;
        }
        
        LocalTime now = LocalTime.now();
        
        // Jei dirba per vidurnaktį (pvz. 22:00 - 02:00)
        if (closingTime.isBefore(openingTime)) {
            return now.isAfter(openingTime) || now.isBefore(closingTime);
        }
        
        return now.isAfter(openingTime) && now.isBefore(closingTime);
    }
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public RestaurantType getRestaurantType() {
        return restaurantType;
    }
    
    public void setRestaurantType(RestaurantType restaurantType) {
        this.restaurantType = restaurantType;
    }
    
    public LocalTime getOpeningTime() {
        return openingTime;
    }
    
    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }
    
    public LocalTime getClosingTime() {
        return closingTime;
    }
    
    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }
    
    public Double getRating() {
        return rating;
    }
    
    public void setRating(Double rating) {
        this.rating = rating;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public RestaurantOwner getOwner() {
        return owner;
    }
    
    public void setOwner(RestaurantOwner owner) {
        this.owner = owner;
    }
    
    public void setDishes(List<Dish> dishes) {
        this.dishes = dishes;
    }
    
    public List<Review> getReviews() {
        return reviews;
    }
    
    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }
    
    public List<Order> getOrders() {
        return orders;
    }
    
    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
    
    @Override
    public String toString() {
        return "Restaurant{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type=" + restaurantType +
                ", rating=" + rating +
                ", isActive=" + isActive +
                '}';
    }
}
