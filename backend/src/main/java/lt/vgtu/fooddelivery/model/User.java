package lt.vgtu.fooddelivery.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstrakti bazinė vartotojo klasė
 * Naudojamas paveldėjimas - visos vartotojų klasės paveldi iš User
 * Realizuoja reikalavimą #2: vartotojai 4 tipų su paveldėjimu
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Integer id;
    
    @Column(unique = true, nullable = false, length = 50)
    protected String username;
    
    @Column(name = "password_hash", nullable = false)
    protected String passwordHash;
    
    @Column(unique = true, nullable = false, length = 100)
    protected String email;
    
    @Column(name = "phone_number", length = 20)
    protected String phoneNumber;
    
    @Column(name = "registration_date")
    protected LocalDateTime registrationDate;
    
    @Column(name = "is_active")
    protected Boolean isActive;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    protected UserRole role;
    
    @Column(name = "created_at")
    protected LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    protected LocalDateTime updatedAt;
    
    // Konstruktoriai
    public User() {
        this.registrationDate = LocalDateTime.now();
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public User(String username, String email, String password) {
        this();
        this.username = username;
        this.email = email;
        this.passwordHash = password; // Turėtų būti hashed
    }
    
    // Abstraktus metodas - kiekvienas vartotojo tipas turi implementuoti
    public abstract String getPermissions();
    
    // CRUD metodai
    
    /**
     * CREATE - naujo objekto kūrimas
     */
    public void create() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * UPDATE - objekto atnaujinimas
     */
    public void update() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * READ - duomenų gavimas (getteriai)
     */
    public String getFullInfo() {
        return String.format("User{id=%d, username='%s', email='%s', role=%s}", 
                           id, username, email, role);
    }
    
    /**
     * DELETE - objekto šalinimas (deaktyvavimas)
     */
    public void delete() {
        this.isActive = false;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Biznis logika
    
    public boolean login(String password) {
        if (!isActive) {
            throw new RuntimeException("Paskyra neaktyvi");
        }
        // BCrypt password check should be here
        return this.passwordHash.equals(password);
    }
    
    public void logout() {
        // Logout logika (pvz., sesijos nutraukimas)
    }
    
    public void updateProfile(String email, String phoneNumber) {
        this.email = email;
        this.phoneNumber = phoneNumber;
        update();
    }
    
    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        update();
    }
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role;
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
    
    // equals, hashCode
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) && 
               Objects.equals(username, user.username);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }
}
