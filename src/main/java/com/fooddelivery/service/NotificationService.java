package com.fooddelivery.service;

import com.fooddelivery.model.Notification;
import com.fooddelivery.model.User;
import com.fooddelivery.repository.NotificationRepository;
import com.fooddelivery.repository.UserRepository;
import com.fooddelivery.util.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void notifyUser(User user, String title, String message, String link) {
        if (user == null) return;
        notificationRepository.save(new Notification(user, title, message, link));
    }

    @Transactional
    public void notifyRole(Role role, String title, String message, String link) {
        List<User> users = userRepository.findByRole(role);
        for (User u : users) {
            notifyUser(u, title, message, link);
        }
    }

    @Transactional
    public void notifyNewOrder(Long orderId, String restaurantName, String customerName) {
        String title = "New Order #" + orderId;
        String message = "New order from " + customerName + " at " + restaurantName;
        String link = "/orders/" + orderId;
        notifyRole(Role.ADMIN, title, message, link);
        notifyRole(Role.RESTAURANT, title, message, link);
        notifyRole(Role.DELIVERY, "Order Ready Soon #" + orderId, "A new order may need delivery soon: " + restaurantName, link);
    }

    public List<Notification> getForUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFlagFalse(userId);
    }

    @Transactional
    public void markRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setReadFlag(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllRead(Long userId) {
        List<Notification> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        for (Notification n : list) {
            n.setReadFlag(true);
        }
        notificationRepository.saveAll(list);
    }
}
