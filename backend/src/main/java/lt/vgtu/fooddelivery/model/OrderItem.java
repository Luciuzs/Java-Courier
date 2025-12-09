package lt.vgtu.fooddelivery.model;

import javax.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne
    @JoinColumn(name = "dish_id", nullable = false)
    private Dish dish;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(name = "price_at_order", nullable = false)
    private Double priceAtOrder;
    
    @Column(nullable = false)
    private Double subtotal;
    
    public OrderItem() {}
    
    public OrderItem(Dish dish, Integer quantity) {
        this.dish = dish;
        this.quantity = quantity;
        this.priceAtOrder = dish.getBasePrice();
        calculateSubtotal();
    }
    
    public void calculateSubtotal() {
        this.subtotal = priceAtOrder * quantity;
    }
    
    public void updateQuantity(Integer quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    
    public Dish getDish() { return dish; }
    public void setDish(Dish dish) { this.dish = dish; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; calculateSubtotal(); }
    
    public Double getPriceAtOrder() { return priceAtOrder; }
    public void setPriceAtOrder(Double priceAtOrder) { this.priceAtOrder = priceAtOrder; }
    
    public Double getSubtotal() { return subtotal; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
    
    @Override
    public String toString() {
        return "OrderItem{dish=" + dish.getName() + ", qty=" + quantity + ", subtotal=" + subtotal + '}';
    }
}
