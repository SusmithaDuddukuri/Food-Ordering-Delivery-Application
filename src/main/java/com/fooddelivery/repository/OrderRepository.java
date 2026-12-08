package com.fooddelivery.repository;

import com.fooddelivery.model.Order;
import com.fooddelivery.util.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerId(Long customerId);
    List<Order> findByRestaurantId(Long restaurantId);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);
}
