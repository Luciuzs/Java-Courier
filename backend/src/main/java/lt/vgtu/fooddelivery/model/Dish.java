package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dishes")
public class Dish {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "base_price", nullable = false)
    private Double basePrice;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DishCategory category;
    
    @Column(columnDefinition = "TEXT")
    private String ingredients;
    
    @Column(name = "is_available")
    private Boolean isAvailable;
    
    @Column(name = "preparation_time")
    private Integer preparationTime;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @ManyToOne
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public Dish() {
        this.isAvailable = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Dish(String name, Double basePrice, Restaurant restaurant) {
        this();
        this.name = name;
        this.basePrice = basePrice;
        this.restaurant = restaurant;
    }
    
    // Reikalavimas #13: Dinaminės kainos
    public Double calculatePrice(Double timeModifier) {
        return basePrice * timeModifier;
    }
    
    public void setAvailability(Boolean available) {
        this.isAvailable = available;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updatePrice(Double newPrice) {
        this.basePrice = newPrice;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Double getBasePrice() { return basePrice; }
    public void setBasePrice(Double basePrice) { this.basePrice = basePrice; }
    
    public DishCategory getCategory() { return category; }
    public void setCategory(DishCategory category) { this.category = category; }
    
    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }
    
    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }
    
    public Integer getPreparationTime() { return preparationTime; }
    public void setPreparationTime(Integer preparationTime) { this.preparationTime = preparationTime; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    @Override
    public String toString() {
        return "Dish{id=" + id + ", name='" + name + "', price=" + basePrice + ", available=" + isAvailable + '}';
    }
}
