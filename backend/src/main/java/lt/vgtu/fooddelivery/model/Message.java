package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    @Column(name = "is_read")
    private Boolean isRead;
    
    public Message() {
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }
    
    public Message(Order order, User sender, String content) {
        this();
        this.order = order;
        this.sender = sender;
        this.content = content;
    }
    
    public void markAsRead() {
        this.isRead = true;
    }
    
    public void update() {
        this.timestamp = LocalDateTime.now();
    }
    
    public void delete() {
        this.content = "[Žinutė ištrinta]";
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    
    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    
    @Override
    public String toString() {
        return "Message{from=" + sender.getUsername() + ", at=" + timestamp + '}';
    }
}
