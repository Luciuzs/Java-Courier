package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Užsakymo klasė
 * Pagrindinė sistemos entitija, siejanti klientą, restoraną ir vairuotoją
 */
@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    @ManyToOne
    @JoinColumn(name = "driver_id")
    private Driver driver;
    
    @Column(name = "total_price", nullable = false)
    private Double totalPrice;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    
    @Column(name = "order_date")
    private LocalDateTime orderDate;
    
    @Column(name = "delivery_address", nullable = false, columnDefinition = "TEXT")
    private String deliveryAddress;
    
    @Column(name = "special_instructions", columnDefinition = "TEXT")
    private String specialInstructions;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;
    
    @Column(name = "price_modifier")
    private Double priceModifier;  // Reikalavimas #13: dinaminės kainos
    
    @Column(name = "loyalty_points_used")
    private Integer loyaltyPointsUsed;  // Reikalavimas #14
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<Message> messages;
    
    // Konstruktoriai
    public Order() {
        this.status = OrderStatus.PENDING;
        this.orderDate = LocalDateTime.now();
        this.totalPrice = 0.0;
        this.priceModifier = 1.0;
        this.loyaltyPointsUsed = 0;
        this.orderItems = new ArrayList<>();
        this.messages = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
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
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Užsakymo valdymas
    
    /**
     * Pridėti patiekalą į užsakymą
     */
    public void addItem(Dish dish, Integer quantity) {
        if (this.status != OrderStatus.PENDING && this.status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Negalima pridėti patiekalų - užsakymas jau apdorojamas");
        }
        
        // Patikrinti ar jau yra toks patiekalas
        for (OrderItem item : orderItems) {
            if (item.getDish().getId().equals(dish.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                item.calculateSubtotal();
                calculateTotal();
                return;
            }
        }
        
        // Sukurti naują OrderItem
        OrderItem item = new OrderItem(dish, quantity);
        item.setOrder(this);
        this.orderItems.add(item);
        calculateTotal();
    }
    
    /**
     * Pašalinti patiekalą iš užsakymo
     */
    public void removeItem(Integer itemId) {
        orderItems.removeIf(item -> item.getId().equals(itemId));
        calculateTotal();
    }
    
    /**
     * Apskaičiuoti bendrą kainą
     */
    public void calculateTotal() {
        double subtotal = 0.0;
        
        for (OrderItem item : orderItems) {
            subtotal += item.getSubtotal();
        }
        
        // Pritaikyti kainų modifikatorių (Reikalavimas #13)
        subtotal *= priceModifier;
        
        // Pritaikyti lojalumo taškų nuolaidą (Reikalavimas #14)
        if (loyaltyPointsUsed > 0) {
            double discount = loyaltyPointsUsed * 0.01; // 1 taškas = 0.01 EUR
            subtotal -= discount;
        }
        
        this.totalPrice = Math.max(0, subtotal); // Negali būti neigiama
    }
    
    /**
     * Reikalavimas #13: Pritaikyti kainų modifikatorių
     */
    public void applyPriceModifier(Double modifier) {
        this.priceModifier = modifier;
        calculateTotal();
    }
    
    /**
     * Reikalavimas #14: Pritaikyti lojalumo taškų nuolaidą
     */
    public void applyLoyaltyDiscount(Integer points) {
        if (points > customer.getLoyaltyPoints()) {
            throw new IllegalArgumentException("Nepakankamai lojalumo taškų");
        }
        
        this.loyaltyPointsUsed = points;
        calculateTotal();
    }
    
    /**
     * Priskirti vairuotoją
     */
    public void assignDriver(Driver driver) {
        if (this.status != OrderStatus.READY_FOR_PICKUP) {
            throw new IllegalStateException("Užsakymas dar neparuoštas");
        }
        
        this.driver = driver;
        this.status = OrderStatus.PICKED_UP;
        update();
    }
    
    /**
     * Atnaujinti statusą
     */
    public void updateStatus(OrderStatus newStatus) {
        // Validacija pagal esamą statusą
        if (!isValidStatusTransition(this.status, newStatus)) {
            throw new IllegalStateException(
                String.format("Negalima pakeisti statuso iš %s į %s", this.status, newStatus)
            );
        }
        
        this.status = newStatus;
        update();
    }
    
    private boolean isValidStatusTransition(OrderStatus current, OrderStatus next) {
        switch (current) {
            case PENDING:
                return next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED:
                return next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED;
            case PREPARING:
                return next == OrderStatus.READY_FOR_PICKUP || next == OrderStatus.CANCELLED;
            case READY_FOR_PICKUP:
                return next == OrderStatus.PICKED_UP || next == OrderStatus.CANCELLED;
            case PICKED_UP:
                return next == OrderStatus.IN_DELIVERY;
            case IN_DELIVERY:
                return next == OrderStatus.COMPLETED;
            case COMPLETED:
            case CANCELLED:
                return false; // Galutiniai statusai
            default:
                return false;
        }
    }
    
    // Reikalavimas #9: Susirašinėjimas
    
    /**
     * Gauti visas žinutes
     */
    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }
    
    /**
     * Pridėti žinutę
     */
    public void addMessage(Message message) {
        message.setOrder(this);
        this.messages.add(message);
    }
    
    /**
     * Patikrinti ar galima rašyti žinutes
     * Reikalavimas #12: Nebegalimas susirašinėjimas prie atliktų užsakymų
     */
    public boolean canSendMessages() {
        return this.status != OrderStatus.COMPLETED && 
               this.status != OrderStatus.CANCELLED;
    }
    
    // Statistika
    
    public int getItemCount() {
        return orderItems.stream()
            .mapToInt(OrderItem::getQuantity)
            .sum();
    }
    
    public String getStatusDescription() {
        switch (status) {
            case PENDING: return "Laukiama patvirtinimo";
            case CONFIRMED: return "Patvirtintas";
            case PREPARING: return "Ruošiamas";
            case READY_FOR_PICKUP: return "Paruoštas";
            case PICKED_UP: return "Vairuotojas paėmė";
            case IN_DELIVERY: return "Pristatomast";
            case COMPLETED: return "Užbaigtas";
            case CANCELLED: return "Atšauktas";
            default: return "Nežinomas";
        }
    }
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public Restaurant getRestaurant() {
        return restaurant;
    }
    
    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
    
    public Driver getDriver() {
        return driver;
    }
    
    public void setDriver(Driver driver) {
        this.driver = driver;
    }
    
    public Double getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public OrderStatus getStatus() {
        return status;
    }
    
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    public String getDeliveryAddress() {
        return deliveryAddress;
    }
    
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
    
    public String getSpecialInstructions() {
        return specialInstructions;
    }
    
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public Double getPriceModifier() {
        return priceModifier;
    }
    
    public void setPriceModifier(Double priceModifier) {
        this.priceModifier = priceModifier;
    }
    
    public Integer getLoyaltyPointsUsed() {
        return loyaltyPointsUsed;
    }
    
    public void setLoyaltyPointsUsed(Integer loyaltyPointsUsed) {
        this.loyaltyPointsUsed = loyaltyPointsUsed;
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
    
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }
    
    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", status=" + status +
                ", totalPrice=" + totalPrice +
                ", itemCount=" + getItemCount() +
                ", orderDate=" + orderDate +
                '}';
    }
}
