package lt.vgtu.fooddelivery.service;

import lt.vgtu.fooddelivery.model.Message;
import lt.vgtu.fooddelivery.model.Order;
import lt.vgtu.fooddelivery.model.OrderStatus;
import lt.vgtu.fooddelivery.model.User;
import lt.vgtu.fooddelivery.repository.MessageRepository;
import lt.vgtu.fooddelivery.repository.OrderRepository;
import lt.vgtu.fooddelivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    // ==================== SEND MESSAGE ====================

    public Message sendMessage(Integer orderId, Integer senderId, String content) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Užsakymas nerastas"));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Siuntėjas nerastas"));

        // Check if messaging is allowed for this order
        if (!order.canSendMessages()) {
            throw new RuntimeException("Negalima siųsti žinučių prie užbaigto užsakymo");
        }

        // Verify sender is part of this order
        if (!isUserPartOfOrder(sender, order)) {
            throw new RuntimeException("Vartotojas neturi prieigos prie šio užsakymo");
        }

        Message message = new Message();
        message.setOrder(order);
        message.setSender(sender);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        message.setIsRead(false);

        return messageRepository.save(message);
    }

    // ==================== GET MESSAGES ====================

    public List<Message> getMessagesForOrder(Integer orderId) {
        return messageRepository.findByOrderId(orderId);
    }

    public List<Message> getUnreadMessagesForUser(Integer userId) {
        return messageRepository.findUnreadMessagesForUser(userId);
    }

    public Long getUnreadMessageCount(Integer userId) {
        return messageRepository.countUnreadForUser(userId);
    }

    public List<Message> getMessagesSentByUser(Integer userId) {
        return messageRepository.findBySenderId(userId);
    }

    // ==================== MARK AS READ ====================

    public void markMessagesAsRead(Integer orderId, Integer userId) {
        messageRepository.markOrderMessagesAsRead(orderId, userId);
    }

    public void markMessageAsRead(Integer messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Žinutė nerasta"));

        message.setIsRead(true);
        messageRepository.save(message);
    }

    // ==================== DELETE MESSAGE ====================

    public void deleteMessage(Integer messageId) {
        messageRepository.deleteById(messageId);
    }

    // ==================== HELPER METHODS ====================

    private boolean isUserPartOfOrder(User user, Order order) {
        // Check if user is customer, restaurant owner, or driver of this order
        // Customer, Driver, RestaurantOwner extend User, so we compare their IDs
        // directly
        if (order.getCustomer().getId().equals(user.getId())) {
            return true;
        }
        if (order.getRestaurant().getOwner().getId().equals(user.getId())) {
            return true;
        }
        if (order.getDriver() != null &&
                order.getDriver().getId().equals(user.getId())) {
            return true;
        }
        return false;
    }
}
