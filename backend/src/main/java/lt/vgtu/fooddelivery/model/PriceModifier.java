package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "price_modifiers")
public class PriceModifier {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week")
    private DayOfWeek dayOfWeek;
    
    @Column(name = "modifier_percentage", nullable = false)
    private Double modifierPercentage;
    
    @Column(name = "is_active")
    private Boolean isActive;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public PriceModifier() {
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
    }
    
    public PriceModifier(String name, Double modifierPercentage) {
        this();
        this.name = name;
        this.modifierPercentage = modifierPercentage;
    }
    
    public boolean isApplicable(LocalDateTime dateTime) {
        if (!isActive) return false;
        
        LocalTime time = dateTime.toLocalTime();
        DayOfWeek day = dateTime.getDayOfWeek();
        
        boolean timeMatches = isTimeInRange(time);
        boolean dayMatches = (dayOfWeek == null || dayOfWeek == day);
        
        return timeMatches && dayMatches;
    }
    
    private boolean isTimeInRange(LocalTime time) {
        if (endTime.isBefore(startTime)) {
            return time.isAfter(startTime) || time.isBefore(endTime);
        }
        return time.isAfter(startTime) && time.isBefore(endTime);
    }
    
    public Double applyModifier(Double basePrice) {
        return basePrice * modifierPercentage;
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(DayOfWeek dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    
    public Double getModifierPercentage() { return modifierPercentage; }
    public void setModifierPercentage(Double modifierPercentage) { this.modifierPercentage = modifierPercentage; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    
    @Override
    public String toString() {
        return "PriceModifier{" + name + ", " + (modifierPercentage * 100 - 100) + "%}";
    }
}
