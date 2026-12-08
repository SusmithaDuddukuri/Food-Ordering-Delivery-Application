package com.fooddelivery.controller;

import com.fooddelivery.model.User;
import com.fooddelivery.service.*;
import com.fooddelivery.util.OrderStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final UserService userService;
    private final OrderService orderService;
    private final RestaurantService restaurantService;
    private final DeliveryService deliveryService;
    private final ReviewService reviewService;

    public DashboardController(UserService userService, OrderService orderService,
                               RestaurantService restaurantService, DeliveryService deliveryService,
                               ReviewService reviewService) {
        this.userService = userService;
        this.orderService = orderService;
        this.restaurantService = restaurantService;
        this.deliveryService = deliveryService;
        this.reviewService = reviewService;
    }

    @GetMapping("/customer")
    public String customerDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("orders", orderService.findByCustomer(user.getId()));
        model.addAttribute("restaurants", restaurantService.findAllActive());
        return "dashboard/customer";
    }

    @GetMapping("/restaurant")
    public String restaurantDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("user", user);
        // For demo, show all restaurants and their orders (in real app filter by owner)
        model.addAttribute("restaurants", restaurantService.findAll());
        model.addAttribute("pendingOrders", orderService.findByStatus(OrderStatus.PENDING));
        model.addAttribute("preparingOrders", orderService.findByStatus(OrderStatus.PREPARING));
        model.addAttribute("readyOrders", orderService.findByStatus(OrderStatus.READY));
        model.addAttribute("allOrders", orderService.findAll());
        return "dashboard/restaurant";
    }
}
