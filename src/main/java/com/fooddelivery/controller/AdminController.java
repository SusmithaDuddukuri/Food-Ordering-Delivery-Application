package com.fooddelivery.controller;

import com.fooddelivery.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RestaurantService restaurantService;
    private final OrderService orderService;
    private final DeliveryService deliveryService;

    public AdminController(UserService userService, RestaurantService restaurantService,
                           OrderService orderService, DeliveryService deliveryService) {
        this.userService = userService;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
        this.deliveryService = deliveryService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalOrders", orderService.findAll().size());
        model.addAttribute("totalRestaurants", restaurantService.findAll().size());
        model.addAttribute("totalPartners", deliveryService.findAllPartners().size());
        model.addAttribute("users", userService.findAll());
        model.addAttribute("orders", orderService.findAll());
        return "admin/dashboard";
    }
}
