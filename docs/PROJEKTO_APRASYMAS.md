# MAISTO UŽSAKYMO SISTEMOS KURSINIS DARBAS
## Programavimo technologijos

---

## 📋 TURINYS

1. [Sistemos apžvalga](#sistemos-apžvalga)
2. [Technologijų stack'as](#technologijų-stackas)
3. [Klasių struktūra](#klasių-struktūra)
4. [Duomenų bazė](#duomenų-bazė)
5. [LAB 1 - Desktop aplikacija](#lab-1-desktop-aplikacija)
6. [LAB 2 - Duomenų bazės integracija](#lab-2-duomenų-bazės-integracija)
7. [LAB 3 - REST API](#lab-3-rest-api)
8. [Reikalavimų įgyvendinimas](#reikalavimų-įgyvendinimas)
9. [Projekto struktūra](#projekto-struktūra)
10. [Instrukcijos](#instrukcijos)

---

## SISTEMOS APŽVALGA

### Tema
Maisto rezervavimo ir valdymo sistema (panašiai kaip Wolt/Bolt Food)

### Vartotojai (4 tipai)
1. **Administratoriai** - pilnas prieigos lygis, CRUD visoms entitijoms
2. **Restoranų savininkai** - valdo savo restoraną, meniu, užsakymus
3. **Klientai** - užsako maistą, seka užsakymo statusą, rašo atsiliepimus
4. **Vairuotojai** - priima ir pristato užsakymus

### Pagrindinės funkcijos
- Autentifikacija su roles (JWT)
- Restoranų ir patiekalų valdymas
- Užsakymų sistemos
- Susirašinėjimas tarp vartotojų
- Atsiliepimų sistema
- Dinaminės kainos pagal laiką
- Bonus taškų programa klientams

---

## TECHNOLOGIJŲ STACK'AS

### Backend
- **Java 11+** (arba Java 17)
- **Spring Boot** 2.7.x / 3.x
  - Spring Data JPA
  - Spring Security (JWT)
  - Spring Web (REST API)
- **MySQL 8.0** / PostgreSQL
- **Maven** / Gradle

### Frontend Desktop (LAB 1)
- **JavaFX** 17+
- **Scene Builder** (optional)
- FXML + CSS

### Frontend Mobile (LAB 3)
- **Android** (Java/Kotlin)
- Retrofit 2 (REST API calls)
- Room Database (optional offline cache)

### Tools
- **Git** - version control
- **Postman** - API testing
- **MySQL Workbench** / DBeaver - DB management
- **IntelliJ IDEA** / Eclipse - IDE

---

## KLASIŲ STRUKTŪRA

### 1. User Hierarchy (Paveldėjimas)

```
User (abstract)
├── Administrator
├── RestaurantOwner
├── Customer
└── Driver
```

#### User.java (Abstrakti bazinė klasė)
```java
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {
    protected Integer id;
    protected String username;
    protected String passwordHash;  // BCrypt hashed
    protected String email;
    protected String phoneNumber;
    protected LocalDateTime registrationDate;
    protected Boolean isActive;
    protected UserRole role;
    
    // Abstract method - kiekviena klasė implementuoja
    public abstract String getPermissions();
    
    // CRUD metodai
    public void create() { ... }
    public void update() { ... }
    public String getFullInfo() { ... }  // READ
    public void delete() { ... }
}
```

#### UserRole (enum)
```java
public enum UserRole {
    ADMIN,
    RESTAURANT_OWNER,
    CUSTOMER,
    DRIVER
}
```

### 2. Core Business Classes

#### Restaurant.java
```java
@Entity
public class Restaurant {
    private Integer id;
    private String name;
    private String description;
    private String address;
    private RestaurantType restaurantType;
    private Time openingTime;
    private Time closingTime;
    private Double rating;
    private Boolean isActive;
    
    @ManyToOne
    private RestaurantOwner owner;
    
    @OneToMany(mappedBy = "restaurant")
    private List<Dish> dishes;
    
    @OneToMany(mappedBy = "restaurant")
    private List<Review> reviews;
    
    // CRUD methods
    // Business logic methods
}
```

#### Dish.java
```java
@Entity
public class Dish {
    private Integer id;
    private String name;
    private String description;
    private Double basePrice;
    private DishCategory category;
    private String ingredients;
    private Boolean isAvailable;
    private Integer preparationTime;
    private String imageUrl;
    
    @ManyToOne
    private Restaurant restaurant;
    
    // Reikalavimas #13: Dinaminės kainos
    public Double calculatePrice(Double timeModifier) {
        return basePrice * timeModifier;
    }
}
```

#### Order.java
```java
@Entity
public class Order {
    private Integer id;
    private Double totalPrice;
    private OrderStatus status;
    private LocalDateTime orderDate;
    private String deliveryAddress;
    private String specialInstructions;
    private PaymentMethod paymentMethod;
    private Double priceModifier;        // Reikalavimas #13
    private Integer loyaltyPointsUsed;   // Reikalavimas #14
    
    @ManyToOne
    private Customer customer;
    
    @ManyToOne
    private Restaurant restaurant;
    
    @ManyToOne
    private Driver driver;
    
    @OneToMany(mappedBy = "order")
    private List<OrderItem> orderItems;
    
    @OneToMany(mappedBy = "order")
    private List<Message> messages;
    
    // CRUD methods
    public void calculateTotal() { ... }
    public void applyPriceModifier(Double modifier) { ... }
    public void applyLoyaltyDiscount(Integer points) { ... }
}
```

#### OrderStatus (enum)
```java
public enum OrderStatus {
    PENDING,           // Naujas užsakymas
    CONFIRMED,         // Restoranas patvirtino
    PREPARING,         // Ruošiamas
    READY_FOR_PICKUP,  // Paruoštas
    PICKED_UP,         // Vairuotojas paėmė
    IN_DELIVERY,       // Pristatomast
    COMPLETED,         // Užbaigtas
    CANCELLED          // Atšauktas
}
```

### 3. Supporting Classes

#### Message.java (Susirašinėjimas)
```java
@Entity
public class Message {
    private Integer id;
    private String content;
    private LocalDateTime timestamp;
    private Boolean isRead;
    
    @ManyToOne
    private Order order;
    
    @ManyToOne
    private User sender;
    
    // CRUD methods
}
```

#### Review.java (Atsiliepimai)
```java
@Entity
public class Review {
    private Integer id;
    private Integer rating;  // 1-5
    private String comment;
    private String response;  // Restorano atsakymas
    private LocalDateTime reviewDate;
    
    @ManyToOne
    private User reviewer;
    
    @ManyToOne
    private User reviewee;  // Null jei vertina restoraną
    
    @ManyToOne
    private Restaurant restaurant;  // Null jei vertina vairuotoją
    
    @ManyToOne
    private Order order;
}
```

#### LoyaltyProgram.java (Bonus taškai)
```java
@Entity
public class LoyaltyProgram {
    private Integer id;
    private Integer pointsBalance;
    private Integer totalPointsEarned;
    private MembershipLevel membershipLevel;
    
    @OneToOne
    private Customer customer;
    
    public void addPoints(Integer amount) { ... }
    public Boolean redeemPoints(Integer amount) { ... }
    public Integer calculatePointsFromOrder(Double orderTotal) { ... }
}
```

#### PriceModifier.java (Dinaminės kainos)
```java
@Entity
public class PriceModifier {
    private Integer id;
    private String name;
    private Time startTime;
    private Time endTime;
    private DayOfWeek dayOfWeek;
    private Double modifierPercentage;  // 1.20 = +20%, 0.80 = -20%
    private Boolean isActive;
    
    public Boolean isApplicable(LocalDateTime dateTime) { ... }
    public Double applyModifier(Double basePrice) { ... }
}
```

---

## DUOMENŲ BAZĖ

### Schema
Žiūrėk `database_schema.sql` failą - ten pilna MySQL schema su:
- 14 lentelių
- Foreign key constraints
- Indexes
- Testiniais duomenimis

### Prisijungimo duomenys (testiniai)
```
URL: jdbc:mysql://localhost:3306/food_delivery_system
User: root
Password: [tavo password]
```

### Testiniai vartotojai
```
Admin:
  username: admin
  password: admin123

Restorano savininkas:
  username: pizzaowner
  password: owner123

Klientas:
  username: customer1
  password: customer123

Vairuotojas:
  username: driver1
  password: driver123
```

---

## LAB 1 - DESKTOP APLIKACIJA (JavaFX)

### Reikalavimai

1. ✅ **Klasių diagrama** su OOP principais [2 balai]
2. ✅ **Visos klasės su CRUD** [1 balas]
3. ✅ **Pagrindinis langas + iššokantys langai** [1 balas]
4. ✅ **Meniu arba Tab'ų juosta** [1 balas]
5. ✅ **Standartiniai elementai** (TextField, Button) [1 balas]
6. ✅ **Sudėtingesni elementai** (TableView, ComboBox) [1 balas]
7. ✅ **Validacija ir klaidų pranešimai** [1 balas]
8. ✅ **CRUD GUI** [2 balai]

### Langų struktūra

#### 1. LoginWindow.fxml
- Username ir Password laukai
- Login mygtukas
- Validacija
- Role-based redirection

#### 2. AdminDashboard.fxml (Administratoriui)
TabPane su:
- **Users Tab** - CRUD vartotojams
  - TableView su users
  - Add/Edit/Delete mygtukai
  - Filtravimas (username, email, role, phone) - Reikalavimas #4
- **Restaurants Tab** - CRUD restoranams
- **Orders Tab** - CRUD užsakymams
  - Filtravimas (status, restaurant, customer, date)
- **Messages Tab** - peržiūra ir redagavimas

#### 3. RestaurantDashboard.fxml (Restorano savininkui)
TabPane su:
- **Menu Tab** - CRUD patiekalams
  - TableView su dishes
  - Add/Edit/Delete/Toggle availability
- **Orders Tab** - užsakymų valdymas
  - Filtravimas (status, date, customer)
  - Change status mygtukai
  - Negalima keisti jei driver priskirtas (Reikalavimas #5)
- **Messages Tab** - susirašinėjimas (read-only, can write)

### CRUD Pavyzdys (User Management)

#### UserTableController.java
```java
@FXML
private TableView<User> userTable;
@FXML
private TableColumn<User, Integer> idColumn;
@FXML
private TableColumn<User, String> usernameColumn;
@FXML
private TableColumn<User, String> emailColumn;
@FXML
private TableColumn<User, String> roleColumn;

// Filtravimo laukai
@FXML
private TextField usernameFilter;
@FXML
private TextField emailFilter;
@FXML
private ComboBox<UserRole> roleFilter;
@FXML
private TextField phoneFilter;

private ObservableList<User> users;

@FXML
public void initialize() {
    // Setup table columns
    idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
    usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
    emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
    roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
    
    // Load users
    loadUsers();
}

@FXML
private void handleAdd() {
    // Atidaryti UserEditDialog
    UserEditDialog dialog = new UserEditDialog();
    Optional<User> result = dialog.showAndWait();
    
    if (result.isPresent()) {
        User newUser = result.get();
        // Save to database (LAB 2)
        users.add(newUser);
    }
}

@FXML
private void handleEdit() {
    User selected = userTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert("Pasirinkite vartotoją");
        return;
    }
    
    UserEditDialog dialog = new UserEditDialog(selected);
    Optional<User> result = dialog.showAndWait();
    
    if (result.isPresent()) {
        User updated = result.get();
        // Update in database
        userTable.refresh();
    }
}

@FXML
private void handleDelete() {
    User selected = userTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert("Pasirinkite vartotoją");
        return;
    }
    
    Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
    confirmation.setTitle("Patvirtinimas");
    confirmation.setContentText("Ar tikrai norite ištrinti?");
    
    Optional<ButtonType> result = confirmation.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
        // Delete from database
        users.remove(selected);
    }
}

@FXML
private void handleFilter() {
    // Filtravimas pagal laukus (Reikalavimas #4)
    String username = usernameFilter.getText();
    String email = emailFilter.getText();
    UserRole role = roleFilter.getValue();
    String phone = phoneFilter.getText();
    
    // Filter logic with streams or database query
    ObservableList<User> filtered = FXCollections.observableArrayList();
    
    for (User user : users) {
        boolean matches = true;
        
        if (!username.isEmpty() && !user.getUsername().contains(username)) {
            matches = false;
        }
        if (!email.isEmpty() && !user.getEmail().contains(email)) {
            matches = false;
        }
        if (role != null && user.getRole() != role) {
            matches = false;
        }
        if (!phone.isEmpty() && !user.getPhoneNumber().contains(phone)) {
            matches = false;
        }
        
        if (matches) {
            filtered.add(user);
        }
    }
    
    userTable.setItems(filtered);
}
```

---

## LAB 2 - DUOMENŲ BAZĖS INTEGRACIJA

### Reikalavimai
1. ✅ **Prisijungimas/atsijungimas** [1.25 balai]
2. ✅ **Duomenų gavimas** (pilnas + filtruotas) [1.25 balai]
3. ✅ **Duomenų įrašymas** [2.5 balo]
4. ✅ **Duomenų šalinimas** [2.5 balo]
5. ✅ **Duomenų redagavimas** [2.5 balo]

### Repository Pattern

#### UserRepository.java
```java
public interface UserRepository extends JpaRepository<User, Integer> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    List<User> findByRole(UserRole role);
    
    List<User> findByIsActiveTrue();
    
    // Filtravimas (Reikalavimas #4)
    @Query("SELECT u FROM User u WHERE " +
           "(:username IS NULL OR u.username LIKE %:username%) AND " +
           "(:email IS NULL OR u.email LIKE %:email%) AND " +
           "(:role IS NULL OR u.role = :role) AND " +
           "(:phone IS NULL OR u.phoneNumber LIKE %:phone%)")
    List<User> findByFilters(@Param("username") String username,
                            @Param("email") String email,
                            @Param("role") UserRole role,
                            @Param("phone") String phone);
}
```

### Service Layer

#### UserService.java
```java
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    // CREATE
    public User createUser(User user) {
        // Hash password
        user.setPasswordHash(BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt()));
        user.create();
        return userRepository.save(user);
    }
    
    // READ
    public User getUserById(Integer id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    // UPDATE
    public User updateUser(Integer id, User userDetails) {
        User user = getUserById(id);
        user.setEmail(userDetails.getEmail());
        user.setPhoneNumber(userDetails.getPhoneNumber());
        user.update();
        return userRepository.save(user);
    }
    
    // DELETE
    public void deleteUser(Integer id) {
        User user = getUserById(id);
        user.delete();  // Soft delete
        userRepository.save(user);
    }
    
    // Filtravimas
    public List<User> filterUsers(String username, String email, 
                                  UserRole role, String phone) {
        return userRepository.findByFilters(username, email, role, phone);
    }
    
    // Autentifikacija
    public User authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AuthenticationException("Invalid credentials"));
        
        if (!user.getIsActive()) {
            throw new AuthenticationException("Account inactive");
        }
        
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid credentials");
        }
        
        return user;
    }
}
```

### JavaFX Integration

#### Modify UserTableController.java
```java
@Autowired
private UserService userService;

private void loadUsers() {
    try {
        List<User> userList = userService.getAllUsers();
        users = FXCollections.observableArrayList(userList);
        userTable.setItems(users);
    } catch (Exception e) {
        showError("Klaida kraunant duomenis: " + e.getMessage());
    }
}

@FXML
private void handleAdd() {
    UserEditDialog dialog = new UserEditDialog();
    Optional<User> result = dialog.showAndWait();
    
    if (result.isPresent()) {
        try {
            User newUser = userService.createUser(result.get());
            users.add(newUser);
            showSuccess("Vartotojas sukurtas sėkmingai");
        } catch (Exception e) {
            showError("Klaida kuriant vartotoją: " + e.getMessage());
        }
    }
}

@FXML
private void handleEdit() {
    User selected = userTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert("Pasirinkite vartotoją");
        return;
    }
    
    UserEditDialog dialog = new UserEditDialog(selected);
    Optional<User> result = dialog.showAndWait();
    
    if (result.isPresent()) {
        try {
            User updated = userService.updateUser(selected.getId(), result.get());
            userTable.refresh();
            showSuccess("Vartotojas atnaujintas sėkmingai");
        } catch (Exception e) {
            showError("Klaida atnaujinant: " + e.getMessage());
        }
    }
}

@FXML
private void handleDelete() {
    User selected = userTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert("Pasirinkite vartotoją");
        return;
    }
    
    Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
    confirmation.setTitle("Patvirtinimas");
    confirmation.setContentText("Ar tikrai norite ištrinti?");
    
    Optional<ButtonType> result = confirmation.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
        try {
            userService.deleteUser(selected.getId());
            users.remove(selected);
            showSuccess("Vartotojas ištrintas sėkmingai");
        } catch (Exception e) {
            showError("Klaida trinant: " + e.getMessage());
        }
    }
}

@FXML
private void handleFilter() {
    String username = usernameFilter.getText();
    String email = emailFilter.getText();
    UserRole role = roleFilter.getValue();
    String phone = phoneFilter.getText();
    
    try {
        List<User> filtered = userService.filterUsers(username, email, role, phone);
        userTable.setItems(FXCollections.observableArrayList(filtered));
    } catch (Exception e) {
        showError("Klaida filtruojant: " + e.getMessage());
    }
}
```

---

## LAB 3 - REST API

### Reikalavimai
1. ✅ **Web serviso veikimas** [1 balas]
2. ✅ **Duomenų gavimas JSON** [2 balai]
3. ✅ **Parametrų perdavimas** [2 balai]
4. ✅ **CRUD klientui ir vairuotojui** [5 balai]

### REST Controllers

#### CustomerController.java
```java
@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private RestaurantService restaurantService;
    
    @Autowired
    private OrderService orderService;
    
    // CREATE - Registracija (Reikalavimas #11)
    @PostMapping("/register")
    public ResponseEntity<CustomerDTO> register(@RequestBody CustomerRegistrationDTO dto) {
        try {
            Customer customer = customerService.register(dto);
            return ResponseEntity.ok(new CustomerDTO(customer));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // READ - Profilio informacija
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getProfile(@PathVariable Integer id) {
        try {
            Customer customer = customerService.getById(id);
            return ResponseEntity.ok(new CustomerDTO(customer));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // UPDATE - Redaguoti profilį (Reikalavimas #11)
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateProfile(
            @PathVariable Integer id,
            @RequestBody CustomerUpdateDTO dto) {
        try {
            Customer updated = customerService.updateProfile(id, dto);
            return ResponseEntity.ok(new CustomerDTO(updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #7: Naršyti restoranus
    @GetMapping("/{id}/restaurants")
    public ResponseEntity<List<RestaurantDTO>> browseRestaurants(
            @PathVariable Integer id,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) RestaurantType type) {
        try {
            List<Restaurant> restaurants = restaurantService.browse(search, type);
            List<RestaurantDTO> dtos = restaurants.stream()
                .map(RestaurantDTO::new)
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #7: Gauti restorano patiekalus
    @GetMapping("/{id}/restaurants/{restaurantId}/dishes")
    public ResponseEntity<List<DishDTO>> getRestaurantDishes(
            @PathVariable Integer id,
            @PathVariable Integer restaurantId) {
        try {
            List<Dish> dishes = restaurantService.getDishes(restaurantId);
            List<DishDTO> dtos = dishes.stream()
                .map(DishDTO::new)
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #7: Sukurti užsakymą
    @PostMapping("/{id}/orders")
    public ResponseEntity<OrderDTO> placeOrder(
            @PathVariable Integer id,
            @RequestBody OrderCreateDTO dto) {
        try {
            Order order = orderService.createOrder(id, dto);
            return ResponseEntity.ok(new OrderDTO(order));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #12: Peržiūrėti užsakymus
    @GetMapping("/{id}/orders")
    public ResponseEntity<List<OrderDTO>> getOrderHistory(
            @PathVariable Integer id,
            @RequestParam(required = false) OrderStatus status) {
        try {
            List<Order> orders = orderService.getCustomerOrders(id, status);
            List<OrderDTO> dtos = orders.stream()
                .map(OrderDTO::new)
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #9: Susirašinėjimas
    @PostMapping("/{id}/orders/{orderId}/messages")
    public ResponseEntity<MessageDTO> sendMessage(
            @PathVariable Integer id,
            @PathVariable Integer orderId,
            @RequestBody MessageCreateDTO dto) {
        try {
            Message message = orderService.sendMessage(id, orderId, dto.getContent());
            return ResponseEntity.ok(new MessageDTO(message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/orders/{orderId}/messages")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable Integer id,
            @PathVariable Integer orderId) {
        try {
            List<Message> messages = orderService.getMessages(orderId);
            List<MessageDTO> dtos = messages.stream()
                .map(MessageDTO::new)
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #10: Atsiliepimai
    @PostMapping("/{id}/reviews")
    public ResponseEntity<ReviewDTO> addReview(
            @PathVariable Integer id,
            @RequestBody ReviewCreateDTO dto) {
        try {
            Review review = reviewService.createReview(id, dto);
            return ResponseEntity.ok(new ReviewDTO(review));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #14: Lojalumo taškai
    @GetMapping("/{id}/loyalty")
    public ResponseEntity<LoyaltyProgramDTO> getLoyaltyProgram(@PathVariable Integer id) {
        try {
            LoyaltyProgram program = customerService.getLoyaltyProgram(id);
            return ResponseEntity.ok(new LoyaltyProgramDTO(program));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
```

#### DriverController.java
```java
@RestController
@RequestMapping("/api/drivers")
@CrossOrigin(origins = "*")
public class DriverController {
    
    @Autowired
    private DriverService driverService;
    
    @Autowired
    private OrderService orderService;
    
    // CREATE - Registracija (Reikalavimas #11)
    @PostMapping("/register")
    public ResponseEntity<DriverDTO> register(@RequestBody DriverRegistrationDTO dto) {
        try {
            Driver driver = driverService.register(dto);
            return ResponseEntity.ok(new DriverDTO(driver));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // READ - Profilio informacija
    @GetMapping("/{id}")
    public ResponseEntity<DriverDTO> getProfile(@PathVariable Integer id) {
        try {
            Driver driver = driverService.getById(id);
            return ResponseEntity.ok(new DriverDTO(driver));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // UPDATE - Redaguoti profilį (Reikalavimas #11)
    @PutMapping("/{id}")
    public ResponseEntity<DriverDTO> updateProfile(
            @PathVariable Integer id,
            @RequestBody DriverUpdateDTO dto) {
        try {
            Driver updated = driverService.updateProfile(id, dto);
            return ResponseEntity.ok(new DriverDTO(updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #8: Peržiūrėti nepaimtus užsakymus
    @GetMapping("/{id}/available-orders")
    public ResponseEntity<List<OrderDTO>> getAvailableOrders(@PathVariable Integer id) {
        try {
            List<Order> orders = orderService.getAvailableForPickup();
            List<OrderDTO> dtos = orders.stream()
                .map(OrderDTO::new)
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #8: Pasiimti užsakymą
    @PostMapping("/{id}/orders/{orderId}/accept")
    public ResponseEntity<OrderDTO> acceptOrder(
            @PathVariable Integer id,
            @PathVariable Integer orderId) {
        try {
            Order order = orderService.assignDriver(orderId, id);
            return ResponseEntity.ok(new OrderDTO(order));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #8: Atnaujinti statusą
    @PutMapping("/{id}/orders/{orderId}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Integer id,
            @PathVariable Integer orderId,
            @RequestBody OrderStatusUpdateDTO dto) {
        try {
            Order order = orderService.updateStatus(orderId, id, dto.getStatus());
            return ResponseEntity.ok(new OrderDTO(order));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #8: Užbaigti pristatymą
    @PostMapping("/{id}/orders/{orderId}/complete")
    public ResponseEntity<OrderDTO> completeDelivery(
            @PathVariable Integer id,
            @PathVariable Integer orderId) {
        try {
            Order order = orderService.completeDelivery(orderId, id);
            return ResponseEntity.ok(new OrderDTO(order));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #12: Peržiūrėti savo užsakymus
    @GetMapping("/{id}/orders")
    public ResponseEntity<List<OrderDTO>> getDeliveryHistory(
            @PathVariable Integer id,
            @RequestParam(required = false) OrderStatus status) {
        try {
            List<Order> orders = orderService.getDriverOrders(id, status);
            List<OrderDTO> dtos = orders.stream()
                .map(OrderDTO::new)
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Atnaujinti vietą
    @PutMapping("/{id}/location")
    public ResponseEntity<Void> updateLocation(
            @PathVariable Integer id,
            @RequestBody LocationUpdateDTO dto) {
        try {
            driverService.updateLocation(id, dto.getLatitude(), dto.getLongitude());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Prieinamumas
    @PutMapping("/{id}/availability")
    public ResponseEntity<DriverDTO> setAvailability(
            @PathVariable Integer id,
            @RequestBody AvailabilityUpdateDTO dto) {
        try {
            Driver driver = driverService.setAvailability(id, dto.isAvailable());
            return ResponseEntity.ok(new DriverDTO(driver));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #9: Susirašinėjimas
    @PostMapping("/{id}/orders/{orderId}/messages")
    public ResponseEntity<MessageDTO> sendMessage(
            @PathVariable Integer id,
            @PathVariable Integer orderId,
            @RequestBody MessageCreateDTO dto) {
        try {
            Message message = orderService.sendMessage(id, orderId, dto.getContent());
            return ResponseEntity.ok(new MessageDTO(message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Reikalavimas #10: Vertinti klientą
    @PostMapping("/{id}/reviews")
    public ResponseEntity<ReviewDTO> addCustomerReview(
            @PathVariable Integer id,
            @RequestBody ReviewCreateDTO dto) {
        try {
            Review review = reviewService.createReview(id, dto);
            return ResponseEntity.ok(new ReviewDTO(review));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
```

### Android Integration (Pavyzdys)

#### ApiService.java
```java
public interface ApiService {
    
    @POST("customers/register")
    Call<CustomerDTO> registerCustomer(@Body CustomerRegistrationDTO dto);
    
    @GET("customers/{id}")
    Call<CustomerDTO> getCustomer(@Path("id") Integer id);
    
    @GET("customers/{id}/restaurants")
    Call<List<RestaurantDTO>> getRestaurants(
        @Path("id") Integer id,
        @Query("search") String search,
        @Query("type") RestaurantType type
    );
    
    @GET("customers/{id}/restaurants/{restaurantId}/dishes")
    Call<List<DishDTO>> getDishes(
        @Path("id") Integer customerId,
        @Path("restaurantId") Integer restaurantId
    );
    
    @POST("customers/{id}/orders")
    Call<OrderDTO> placeOrder(
        @Path("id") Integer id,
        @Body OrderCreateDTO dto
    );
    
    @GET("customers/{id}/orders")
    Call<List<OrderDTO>> getOrders(
        @Path("id") Integer id,
        @Query("status") OrderStatus status
    );
}
```

#### RetrofitClient.java
```java
public class RetrofitClient {
    
    private static final String BASE_URL = "http://10.0.2.2:8080/api/";
    private static Retrofit retrofit = null;
    
    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    
    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}
```

---

## REIKALAVIMŲ ĮGYVENDINIMAS

### ✅ Pilnai įgyvendinti reikalavimai

| # | Reikalavimas | Kaip realizuota |
|---|--------------|-----------------|
| 1 | Autentifikacija, roles | JWT, Spring Security, role-based access |
| 2 | 4 vartotojų tipai, paveldėjimas | User → Admin/Owner/Customer/Driver |
| 3 | Admin CRUD teisės | AdminController, AdminService |
| 4 | Filtravimas | Repository queries, JavaFX filtrai |
| 5 | Restoranų patiekalų valdymas | RestaurantDashboard, status validation |
| 6 | Restoranų susirašinėjimas | MessageController, read-only UI |
| 7 | Klientų užsakymai | Android app, REST API |
| 8 | Vairuotojų pristatymai | DriverController, status updates |
| 9 | Susirašinėjimas | Message entity, REST endpoints |
| 10 | Atsiliepimai | Review entity, rating system |
| 11 | Paskyrų kūrimas | Registration endpoints |
| 12 | Užsakymų peržiūra | Order history endpoints |
| 13 | Dinaminės kainos | PriceModifier entity |
| 14 | Bonus taškai | LoyaltyProgram entity |

---

## PROJEKTO STRUKTŪRA

```
food-delivery-system/
├── backend/                    # Spring Boot aplikacija
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── lt/vgtu/fooddelivery/
│   │   │   │       ├── model/              # Entity klasės
│   │   │   │       │   ├── User.java
│   │   │   │       │   ├── Administrator.java
│   │   │   │       │   ├── Customer.java
│   │   │   │       │   ├── Driver.java
│   │   │   │       │   ├── RestaurantOwner.java
│   │   │   │       │   ├── Restaurant.java
│   │   │   │       │   ├── Dish.java
│   │   │   │       │   ├── Order.java
│   │   │   │       │   ├── OrderItem.java
│   │   │   │       │   ├── Message.java
│   │   │   │       │   ├── Review.java
│   │   │   │       │   ├── LoyaltyProgram.java
│   │   │   │       │   └── PriceModifier.java
│   │   │   │       ├── repository/         # JPA Repositories
│   │   │   │       ├── service/            # Business logic
│   │   │   │       ├── controller/         # REST Controllers
│   │   │   │       ├── dto/                # Data Transfer Objects
│   │   │   │       ├── config/             # Configuration
│   │   │   │       └── security/           # JWT, Security
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── data.sql
│   │   └── test/
│   └── pom.xml
│
├── desktop/                    # JavaFX aplikacija (LAB 1 + 2)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── lt/vgtu/fooddelivery/desktop/
│   │   │   │       ├── controller/
│   │   │   │       │   ├── LoginController.java
│   │   │   │       │   ├── AdminDashboardController.java
│   │   │   │       │   ├── RestaurantDashboardController.java
│   │   │   │       │   └── UserTableController.java
│   │   │   │       ├── service/
│   │   │   │       ├── model/
│   │   │   │       └── Main.java
│   │   │   └── resources/
│   │   │       ├── fxml/
│   │   │       │   ├── Login.fxml
│   │   │       │   ├── AdminDashboard.fxml
│   │   │       │   └── RestaurantDashboard.fxml
│   │   │       └── css/
│   │   │           └── styles.css
│   │   └── test/
│   └── pom.xml
│
├── android/                    # Android aplikacija (LAB 3)
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/
│   │   │   │   │   └── lt/vgtu/fooddelivery/
│   │   │   │   │       ├── activity/
│   │   │   │   │       ├── fragment/
│   │   │   │   │       ├── adapter/
│   │   │   │   │       ├── model/
│   │   │   │   │       ├── api/
│   │   │   │   │       └── util/
│   │   │   │   └── res/
│   │   │   │       ├── layout/
│   │   │   │       ├── values/
│   │   │   │       └── drawable/
│   │   └── build.gradle
│   └── build.gradle
│
├── docs/                       # Dokumentacija
│   ├── class_diagram.puml
│   ├── er_diagram.png
│   ├── sequence_diagrams/
│   └── user_manual.pdf
│
├── database/
│   └── schema.sql
│
└── README.md
```

---

## INSTRUKCIJOS

### 1. Duomenų bazės sukūrimas

```bash
# Prisijungti prie MySQL
mysql -u root -p

# Sukurti duomenų bazę
CREATE DATABASE food_delivery_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Importuoti schemą
mysql -u root -p food_delivery_system < database_schema.sql
```

### 2. Backend paleidimas

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

API bus pasiekiamas: http://localhost:8080/api

### 3. Desktop aplikacija

```bash
cd desktop
mvn clean javafx:run
```

### 4. Android aplikacija

1. Atidaryti projektą Android Studio
2. Pakeisti `BASE_URL` į savo kompiuterio IP
3. Run → Run 'app'

---

## TESTINIAI DUOMENYS

### Vartotojai

| Role | Username | Password | Email |
|------|----------|----------|-------|
| Admin | admin | admin123 | admin@fooddelivery.lt |
| Owner | pizzaowner | owner123 | owner@pizzaplace.lt |
| Customer | customer1 | customer123 | customer@email.lt |
| Driver | driver1 | driver123 | driver@delivery.lt |

### Restoranai
- Pizza Place (Pizza, 4.5★)

### Patiekalai
- Margarita - 8.99 EUR
- Pepperoni - 10.99 EUR
- Coca Cola - 2.50 EUR

---

## NAUDINGOS NUORODOS

- Spring Boot Docs: https://spring.io/projects/spring-boot
- JavaFX Docs: https://openjfx.io/
- JPA Tutorial: https://www.baeldung.com/jpa-hibernate-tutorial
- JWT Tutorial: https://www.baeldung.com/spring-security-oauth-jwt
- Retrofit Docs: https://square.github.io/retrofit/
- PlantUML: http://www.plantuml.com/

---

## AUTORIUS

Vardas Pavardė  
Grupė: [kodas]  
Vilnius, 2024
