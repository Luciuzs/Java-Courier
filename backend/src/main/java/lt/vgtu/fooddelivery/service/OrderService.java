package lt.vgtu.fooddelivery.service;

import lt.vgtu.fooddelivery.model.*;
import lt.vgtu.fooddelivery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private LoyaltyProgramRepository loyaltyProgramRepository;

    // ==================== ORDER CRUD ====================

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Integer id) {
        return orderRepository.findById(id);
    }

    public List<Order> getOrdersByCustomer(Integer customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public List<Order> getOrdersByRestaurant(Integer restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    public List<Order> getOrdersByDriver(Integer driverId) {
        return orderRepository.findByDriverId(driverId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public List<Order> getPendingOrders() {
        return orderRepository.findPendingOrders();
    }

    public List<Order> getAvailableOrdersForDrivers() {
        return orderRepository.findOrdersReadyForPickup();
    }

    // ==================== CREATE ORDER ====================

    public Order createOrder(Integer customerId, Integer restaurantId, String deliveryAddress,
            String specialInstructions, PaymentMethod paymentMethod,
            List<OrderItem> items) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Klientas nerastas"));

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restoranas nerastas"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setDeliveryAddress(deliveryAddress);
        order.setSpecialInstructions(specialInstructions);
        order.setPaymentMethod(paymentMethod);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        // Add items to order
        Double totalPrice = 0.0;
        for (OrderItem item : items) {
            order.addItem(item.getDish(), item.getQuantity());
            totalPrice += item.getSubtotal();
        }

        order.setTotalPrice(totalPrice);

        return orderRepository.save(order);
    }

    // ==================== UPDATE ORDER STATUS ====================

    public Order updateOrderStatus(Integer orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Užsakymas nerastas"));

        order.updateStatus(newStatus);

        // If order is completed, update customer loyalty points
        if (newStatus == OrderStatus.COMPLETED) {
            completeOrderAndAwardPoints(order);
        }

        return orderRepository.save(order);
    }

    // ==================== DRIVER ASSIGNMENT ====================

    public Order assignDriverToOrder(Integer orderId, Integer driverId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Užsakymas nerastas"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Vairuotojas nerastas"));

        if (!driver.getIsAvailable()) {
            throw new RuntimeException("Vairuotojas nėra prieinamas");
        }

        order.assignDriver(driver);

        // Update driver availability
        driver.setIsAvailable(false);
        driverRepository.save(driver);

        return orderRepository.save(order);
    }

    public List<Driver> getAvailableDrivers() {
        return driverRepository.findByIsAvailableTrue();
    }

    // ==================== PRICE MODIFIERS & LOYALTY ====================

    public Order applyPriceModifier(Integer orderId, Double modifier) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Užsakymas nerastas"));

        order.applyPriceModifier(modifier);
        return orderRepository.save(order);
    }

    public Order applyLoyaltyDiscount(Integer orderId, Integer points) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Užsakymas nerastas"));

        Customer customer = order.getCustomer();

        if (customer.getLoyaltyPoints() < points) {
            throw new RuntimeException("Nepakanka lojalumo taškų");
        }

        order.applyLoyaltyDiscount(points);

        // Deduct points from customer
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() - points);
        customerRepository.save(customer);

        return orderRepository.save(order);
    }

    private void completeOrderAndAwardPoints(Order order) {
        Customer customer = order.getCustomer();

        // Award 1 point for every 10 EUR spent
        Integer pointsEarned = (int) (order.getTotalPrice() / 10);

        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + pointsEarned);
        customerRepository.save(customer);

        // Update loyalty program if exists
        Optional<LoyaltyProgram> loyaltyProgramOpt = loyaltyProgramRepository.findByCustomerId(customer.getId());

        if (loyaltyProgramOpt.isPresent()) {
            LoyaltyProgram program = loyaltyProgramOpt.get();
            program.addPoints(pointsEarned);
            loyaltyProgramRepository.save(program);
        }
    }

    // ==================== CANCEL ORDER ====================

    public void cancelOrder(Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Užsakymas nerastas"));

        if (order.getStatus() == OrderStatus.COMPLETED ||
                order.getStatus() == OrderStatus.CANCELLED) {
            throw new RuntimeException("Negalima atšaukti užbaigto ar jau atšaukto užsakymo");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());

        // Free up driver if assigned
        if (order.getDriver() != null) {
            Driver driver = order.getDriver();
            driver.setIsAvailable(true);
            driverRepository.save(driver);
        }

        orderRepository.save(order);
    }

    // ==================== STATISTICS ====================

    public long getTotalOrdersCount() {
        return orderRepository.count();
    }

    public Double getTotalRevenue() {
        List<Order> completedOrders = orderRepository.findByStatus(OrderStatus.COMPLETED);
        return completedOrders.stream()
                .mapToDouble(Order::getTotalPrice)
                .sum();
    }

    public long getOrderCountByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status).size();
    }
}
