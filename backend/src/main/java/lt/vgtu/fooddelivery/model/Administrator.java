package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Administratoriaus klasė - paveldi iš User
 * Turi visas CRUD teises sistemoje (Reikalavimas #3)
 */
@Entity
@Table(name = "administrators")
@PrimaryKeyJoinColumn(name = "user_id")
public class Administrator extends User {
    
    @Column(name = "access_level")
    private Integer accessLevel;
    
    // Konstruktoriai
    public Administrator() {
        super();
        this.role = UserRole.ADMIN;
        this.accessLevel = 1;
    }
    
    public Administrator(String username, String email, String password) {
        super(username, email, password);
        this.role = UserRole.ADMIN;
        this.accessLevel = 1;
    }
    
    // Implementuojamas abstraktus metodas iš User
    @Override
    public String getPermissions() {
        return "FULL_ACCESS,MANAGE_USERS,MANAGE_RESTAURANTS,MANAGE_ORDERS," +
               "VIEW_ALL_MESSAGES,GENERATE_REPORTS,RESOLVE_DISPUTES";
    }
    
    // CRUD funkcijos vartotojams (Reikalavimas #3)
    
    /**
     * CREATE - Sukurti naują vartotoją
     */
    public User createUser(User user) {
        // Logika naujam vartotojui sukurti
        user.create();
        return user;
    }
    
    /**
     * READ - Gauti vartotoją pagal ID
     */
    public User getUser(Integer userId) {
        // Logika vartotojui gauti
        return null; // Implementuojama su repository
    }
    
    /**
     * UPDATE - Atnaujinti vartotojo duomenis
     */
    public void updateUser(User user) {
        user.update();
        // Išsaugojama DB
    }
    
    /**
     * DELETE - Ištrinti vartotoją
     */
    public void deleteUser(User user) {
        user.delete();
        // Išsaugojama DB
    }
    
    // CRUD funkcijos restoranams
    
    public Restaurant createRestaurant(Restaurant restaurant) {
        restaurant.create();
        return restaurant;
    }
    
    public void updateRestaurant(Restaurant restaurant) {
        restaurant.update();
    }
    
    public void deleteRestaurant(Restaurant restaurant) {
        restaurant.delete();
    }
    
    // CRUD funkcijos užsakymams
    
    public Order createOrder(Order order) {
        order.create();
        return order;
    }
    
    public void updateOrder(Order order) {
        order.update();
    }
    
    public void deleteOrder(Order order) {
        order.delete();
    }
    
    // Filtravimas (Reikalavimas #4)
    
    /**
     * Filtruoti vartotojus pagal įvairius požymius
     * @param username filtras pagal vartotojo vardą
     * @param email filtras pagal el. paštą
     * @param role filtras pagal rolę
     * @param phoneNumber filtras pagal telefono numerį
     */
    public List<User> filterUsers(String username, String email, 
                                   UserRole role, String phoneNumber) {
        List<User> users = new ArrayList<>();
        // Filtravimo logika su Repository
        return users;
    }
    
    /**
     * Filtruoti užsakymus pagal įvairius požymius
     */
    public List<Order> filterOrders(OrderStatus status, Integer restaurantId,
                                     Integer customerId, String orderDate) {
        List<Order> orders = new ArrayList<>();
        // Filtravimo logika
        return orders;
    }
    
    // Papildomos administratoriaus funkcijos
    
    public void manageUsers() {
        // Vartotojų valdymas
    }
    
    public void manageRestaurants() {
        // Restoranų valdymas
    }
    
    public void manageOrders() {
        // Užsakymų valdymas
    }
    
    public List<Message> viewAllMessages() {
        // Peržiūrėti visus susirašinėjimus (Reikalavimas #9)
        return new ArrayList<>();
    }
    
    public String generateReports() {
        // Generuoti ataskaitas
        return "Report data";
    }
    
    public void resolveDisputes() {
        // Spręsti problemas
    }
    
    // CRUD funkcijos žinutėms (Reikalavimas #9)
    
    /**
     * Redaguoti žinutę
     */
    public void editMessage(Message message, String newContent) {
        message.setContent(newContent);
        message.update();
    }
    
    /**
     * Ištrinti žinutę
     */
    public void deleteMessage(Message message) {
        message.delete();
    }
    
    // Getters and Setters
    
    public Integer getAccessLevel() {
        return accessLevel;
    }
    
    public void setAccessLevel(Integer accessLevel) {
        this.accessLevel = accessLevel;
    }
    
    @Override
    public String toString() {
        return "Administrator{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", accessLevel=" + accessLevel +
                ", isActive=" + isActive +
                '}';
    }
}
