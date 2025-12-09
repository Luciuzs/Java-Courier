package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Vairuotojo klasė - paveldi iš User
 * Realizuoja reikalavimus:
 * #8: Vairuotojai mato nepaimtus užsakymus ir pasiima pristatymui
 * #11: Vairuotojai kuria paskyras per mobilią programėlę
 * #12: Vairuotojai peržiūri savo užsakymus
 */
@Entity
@Table(name = "drivers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Driver extends User {
    
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;
    
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;
    
    @Column(name = "vehicle_type", length = 50)
    private String vehicleType;
    
    @Column(name = "vehicle_number", length = 20)
    private String vehicleNumber;
    
    @Column(name = "license_number", length = 50)
    private String licenseNumber;
    
    @Column(name = "current_latitude")
    private Double currentLatitude;
    
    @Column(name = "current_longitude")
    private Double currentLongitude;
    
    @Column(name = "is_available")
    private Boolean isAvailable;
    
    @Column(name = "completed_deliveries")
    private Integer completedDeliveries;
    
    // Ryšys su užsakymais
    @OneToMany(mappedBy = "driver", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> assignedOrders;
    
    // Konstruktoriai
    public Driver() {
        super();
        this.role = UserRole.DRIVER;
        this.isAvailable = true;
        this.completedDeliveries = 0;
        this.assignedOrders = new ArrayList<>();
    }
    
    public Driver(String username, String email, String password,
                  String firstName, String lastName) {
        super(username, email, password);
        this.role = UserRole.DRIVER;
        this.firstName = firstName;
        this.lastName = lastName;
        this.isAvailable = true;
        this.completedDeliveries = 0;
        this.assignedOrders = new ArrayList<>();
    }
    
    @Override
    public String getPermissions() {
        return "VIEW_AVAILABLE_ORDERS,ACCEPT_ORDERS,UPDATE_ORDER_STATUS," +
               "UPDATE_LOCATION,COMPLETE_DELIVERY,VIEW_OWN_DELIVERIES," +
               "MANAGE_OWN_PROFILE";
    }
    
    // Reikalavimas #8: Peržiūrėti nepaimtus užsakymus
    public List<Order> viewAvailableOrders() {
        // Grąžina užsakymus su statusu READY_FOR_PICKUP
        List<Order> availableOrders = new ArrayList<>();
        // Logika su repository
        return availableOrders;
    }
    
    /**
     * Filtruoti užsakymus pagal atstumą
     */
    public List<Order> viewNearbyOrders(double maxDistance) {
        if (currentLatitude == null || currentLongitude == null) {
            throw new IllegalStateException("Vairuotojo vieta nenustatyta");
        }
        
        List<Order> nearbyOrders = new ArrayList<>();
        // Logika filtruoti pagal atstumą
        return nearbyOrders;
    }
    
    // Reikalavimas #8: Pasiimti užsakymą pristatymui
    public void acceptOrder(Order order) {
        if (!this.isAvailable) {
            throw new IllegalStateException("Vairuotojas užimtas");
        }
        
        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new IllegalStateException("Užsakymas dar neparuoštas");
        }
        
        order.setDriver(this);
        order.setStatus(OrderStatus.PICKED_UP);
        this.assignedOrders.add(order);
        this.isAvailable = false;
    }
    
    // Reikalavimas #8: Atnaujinti užsakymo statusą
    public void updateOrderStatus(Order order, OrderStatus newStatus) {
        if (!this.assignedOrders.contains(order)) {
            throw new IllegalStateException("Šis užsakymas nėra priskirtas šiam vairuotojui");
        }
        
        order.setStatus(newStatus);
        order.update();
    }
    
    // Reikalavimas #8: Užbaigti pristatymą
    public void completeDelivery(Order order) {
        if (!this.assignedOrders.contains(order)) {
            throw new IllegalStateException("Šis užsakymas nėra priskirtas šiam vairuotojui");
        }
        
        order.setStatus(OrderStatus.COMPLETED);
        order.update();
        
        this.completedDeliveries++;
        this.isAvailable = true;
    }
    
    // Atnaujinti dabartinę vietą
    public void updateLocation(double latitude, double longitude) {
        this.currentLatitude = latitude;
        this.currentLongitude = longitude;
        this.update();
    }
    
    public Location getCurrentLocation() {
        if (currentLatitude != null && currentLongitude != null) {
            return new Location(currentLatitude, currentLongitude);
        }
        return null;
    }
    
    // Reikalavimas #12: Peržiūrėti savo užsakymus
    public List<Order> viewDeliveryHistory() {
        return new ArrayList<>(this.assignedOrders);
    }
    
    public List<Order> viewDeliveryHistory(OrderStatus status) {
        List<Order> filtered = new ArrayList<>();
        for (Order order : assignedOrders) {
            if (order.getStatus() == status) {
                filtered.add(order);
            }
        }
        return filtered;
    }
    
    // Reikalavimas #10: Palikti atsiliepimus apie klientus
    public Review addCustomerReview(Order order, Customer customer,
                                   int rating, String comment) {
        if (!this.assignedOrders.contains(order)) {
            throw new IllegalStateException("Galite vertinti tik savo pristatytų užsakymų klientus");
        }
        
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new IllegalStateException("Galite vertinti tik užbaigtus užsakymus");
        }
        
        Review review = new Review();
        review.setReviewer(this);
        review.setReviewee(customer);
        review.setOrder(order);
        review.setRating(rating);
        review.setComment(comment);
        
        return review;
    }
    
    // Reikalavimas #11: Redaguoti savo informaciją
    public void editProfile(String firstName, String lastName,
                           String vehicleType, String vehicleNumber,
                           String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
        this.phoneNumber = phoneNumber;
        this.update();
    }
    
    // Reikalavimas #9: Susirašinėjimas
    public Message sendMessage(Order order, String content) {
        if (!this.assignedOrders.contains(order)) {
            throw new IllegalStateException("Galite rašyti tik savo užsakymų susirašinėjimuose");
        }
        
        Message message = new Message();
        message.setOrder(order);
        message.setSender(this);
        message.setContent(content);
        return message;
    }
    
    // Prieinamumas
    public void setAvailable(boolean available) {
        this.isAvailable = available;
        this.update();
    }
    
    // Statistika
    public double getAverageRating() {
        // Apskaičiuoti vidutinį įvertinimą iš atsiliepimų
        return 0.0; // Implementuojama su repository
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
    
    public String getVehicleType() {
        return vehicleType;
    }
    
    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }
    
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    
    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
    
    public String getLicenseNumber() {
        return licenseNumber;
    }
    
    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }
    
    public Double getCurrentLatitude() {
        return currentLatitude;
    }
    
    public void setCurrentLatitude(Double currentLatitude) {
        this.currentLatitude = currentLatitude;
    }
    
    public Double getCurrentLongitude() {
        return currentLongitude;
    }
    
    public void setCurrentLongitude(Double currentLongitude) {
        this.currentLongitude = currentLongitude;
    }
    
    public Boolean getIsAvailable() {
        return isAvailable;
    }
    
    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
    
    public Integer getCompletedDeliveries() {
        return completedDeliveries;
    }
    
    public void setCompletedDeliveries(Integer completedDeliveries) {
        this.completedDeliveries = completedDeliveries;
    }
    
    public List<Order> getAssignedOrders() {
        return assignedOrders;
    }
    
    public void setAssignedOrders(List<Order> assignedOrders) {
        this.assignedOrders = assignedOrders;
    }
    
    @Override
    public String toString() {
        return "Driver{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", name='" + getFullName() + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", isAvailable=" + isAvailable +
                ", completedDeliveries=" + completedDeliveries +
                '}';
    }
}
