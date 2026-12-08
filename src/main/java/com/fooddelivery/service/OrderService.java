package com.fooddelivery.service;

import com.fooddelivery.model.*;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.util.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuService menuService;
    private final NotificationService notificationService;

    public OrderService(OrderRepository orderRepository, MenuService menuService,
                        NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.menuService = menuService;
        this.notificationService = notificationService;
    }

    public List<Order> findByCustomer(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId);
    }

    public List<Order> findByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    @Transactional
    public Order createOrder(User customer, Restaurant restaurant, String deliveryAddress,
                             String city, String area, String pincode,
                             String paymentMethod, String notes, List<OrderItemRequest> items) {
        Order order = new Order();
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setDeliveryAddress(deliveryAddress);
        order.setCity(city);
        order.setArea(area);
        order.setPincode(pincode);
        order.setPaymentMethod(paymentMethod);
        order.setNotes(notes);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest req : items) {
            MenuItem menuItem = menuService.findById(req.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found: " + req.getMenuItemId()));
            OrderItem oi = new OrderItem();
            oi.setMenuItem(menuItem);
            oi.setQuantity(req.getQuantity());
            oi.setUnitPrice(menuItem.getPrice());
            oi.setTotalPrice(menuItem.getPrice().multiply(BigDecimal.valueOf(req.getQuantity())));
            oi.setSpecialInstructions(req.getSpecialInstructions());
            order.addOrderItem(oi);
            total = total.add(oi.getTotalPrice());
        }
        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);

        // Notify Admin, Restaurant, Delivery
        try {
            notificationService.notifyNewOrder(saved.getId(),
                    restaurant.getName(),
                    customer.getName());
        } catch (Exception e) {
            // do not fail order if notification fails
        }
        return saved;
    }

    @Transactional
    public Order updateStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        Order saved = orderRepository.save(order);

        // Notify customer on status change
        try {
            notificationService.notifyUser(order.getCustomer(),
                    "Order #" + orderId + " updated",
                    "Your order status is now: " + status,
                    "/orders/" + orderId + "/track");
        } catch (Exception ignored) {}
        return saved;
    }

    @Transactional
    public Order save(Order order) {
        return orderRepository.save(order);
    }

    public static class OrderItemRequest {
        private Long menuItemId;
        private Integer quantity;
        private String specialInstructions;
        public Long getMenuItemId() { return menuItemId; }
        public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public String getSpecialInstructions() { return specialInstructions; }
        public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }
    }
}
