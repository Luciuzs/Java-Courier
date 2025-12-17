package lt.vgtu.fooddelivery.service;

import lt.vgtu.fooddelivery.model.*;
import lt.vgtu.fooddelivery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdministratorRepository administratorRepository;

    @Autowired
    private RestaurantOwnerRepository restaurantOwnerRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DriverRepository driverRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ==================== AUTHENTICATION ====================

    public User authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("Vartotojas nerastas");
        }

        User user = userOpt.get();

        if (!user.getIsActive()) {
            throw new RuntimeException("Paskyra neaktyvi");
        }

        // Check password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Neteisingas slaptažodis");
        }

        return user;
    }

    // ==================== USER CRUD ====================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Integer id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    public List<User> getActiveUsers() {
        return userRepository.findByIsActive(true);
    }

    // ==================== CREATE USERS BY ROLE ====================

    public Administrator createAdministrator(String username, String email, String password,
            String phoneNumber, Integer accessLevel) {
        // Check if username or email already exists
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Vartotojo vardas jau užimtas");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("El. paštas jau užimtas");
        }

        // Administrator extends User, so we create it directly
        Administrator admin = new Administrator();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setPhoneNumber(phoneNumber);
        admin.setRole(UserRole.ADMIN);
        admin.setRegistrationDate(LocalDateTime.now());
        admin.setIsActive(true);
        admin.setAccessLevel(accessLevel != null ? accessLevel : 1);

        return administratorRepository.save(admin);
    }

    public RestaurantOwner createRestaurantOwner(String username, String email, String password,
            String phoneNumber, String businessLicense) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Vartotojo vardas jau užimtas");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("El. paštas jau užimtas");
        }

        // RestaurantOwner extends User
        RestaurantOwner owner = new RestaurantOwner();
        owner.setUsername(username);
        owner.setEmail(email);
        owner.setPasswordHash(passwordEncoder.encode(password));
        owner.setPhoneNumber(phoneNumber);
        owner.setRole(UserRole.RESTAURANT_OWNER);
        owner.setRegistrationDate(LocalDateTime.now());
        owner.setIsActive(true);
        owner.setBusinessLicense(businessLicense);

        return restaurantOwnerRepository.save(owner);
    }

    public Customer createCustomer(String username, String email, String password,
            String phoneNumber, String firstName, String lastName, String address) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Vartotojo vardas jau užimtas");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("El. paštas jau užimtas");
        }

        // Customer extends User
        Customer customer = new Customer();
        customer.setUsername(username);
        customer.setEmail(email);
        customer.setPasswordHash(passwordEncoder.encode(password));
        customer.setPhoneNumber(phoneNumber);
        customer.setRole(UserRole.CUSTOMER);
        customer.setRegistrationDate(LocalDateTime.now());
        customer.setIsActive(true);
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setAddress(address);
        customer.setLoyaltyPoints(0);

        return customerRepository.save(customer);
    }

    public Driver createDriver(String username, String email, String password,
            String phoneNumber, String firstName, String lastName,
            String vehicleType, String vehicleNumber, String licenseNumber) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Vartotojo vardas jau užimtas");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("El. paštas jau užimtas");
        }

        // Driver extends User
        Driver driver = new Driver();
        driver.setUsername(username);
        driver.setEmail(email);
        driver.setPasswordHash(passwordEncoder.encode(password));
        driver.setPhoneNumber(phoneNumber);
        driver.setRole(UserRole.DRIVER);
        driver.setRegistrationDate(LocalDateTime.now());
        driver.setIsActive(true);
        driver.setFirstName(firstName);
        driver.setLastName(lastName);
        driver.setVehicleType(vehicleType);
        driver.setVehicleNumber(vehicleNumber);
        driver.setLicenseNumber(licenseNumber);
        driver.setIsAvailable(true);
        driver.setCompletedDeliveries(0);

        return driverRepository.save(driver);
    }

    // ==================== UPDATE ====================

    public User updateUser(Integer id, String email, String phoneNumber) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vartotojas nerastas"));

        user.updateProfile(email, phoneNumber);
        return userRepository.save(user);
    }

    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Vartotojas nerastas"));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("Neteisingas senas slaptažodis");
        }

        user.changePassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // ==================== DELETE ====================

    public void deactivateUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vartotojas nerastas"));

        user.delete();
        userRepository.save(user);
    }

    public void activateUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vartotojas nerastas"));

        user.setIsActive(true);
        user.update();
        userRepository.save(user);
    }

    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }
}
