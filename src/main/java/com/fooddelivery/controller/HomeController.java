package com.fooddelivery.controller;

import com.fooddelivery.service.OrderService;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final RestaurantService restaurantService;
    private final OrderService orderService;

    public HomeController(RestaurantService restaurantService, OrderService orderService) {
        this.restaurantService = restaurantService;
        this.orderService = orderService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("restaurants", restaurantService.findAllActive());
        model.addAttribute("totalRestaurants", restaurantService.findAllActive().size());
        model.addAttribute("totalOrders", orderService.findAll().size());
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        for (GrantedAuthority authority : auth.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_ADMIN".equals(role)) {
                return "redirect:/admin/dashboard";
            }
            if ("ROLE_RESTAURANT".equals(role)) {
                return "redirect:/dashboard/restaurant";
            }
            if ("ROLE_DELIVERY".equals(role)) {
                return "redirect:/delivery/assignments";
            }
        }
        // Default to customer
        return "redirect:/dashboard/customer";
    }
}
