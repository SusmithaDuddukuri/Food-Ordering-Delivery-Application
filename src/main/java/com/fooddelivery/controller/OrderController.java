package com.fooddelivery.controller;

import com.fooddelivery.model.*;
import com.fooddelivery.service.*;
import com.fooddelivery.util.OrderStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final RestaurantService restaurantService;
    private final MenuService menuService;
    private final DeliveryService deliveryService;

    public OrderController(OrderService orderService, UserService userService,
                           RestaurantService restaurantService, MenuService menuService,
                           DeliveryService deliveryService) {
        this.orderService = orderService;
        this.userService = userService;
        this.restaurantService = restaurantService;
        this.menuService = menuService;
        this.deliveryService = deliveryService;
    }

    @GetMapping("/my")
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("orders", orderService.findByCustomer(user.getId()));
        return "orders/list";
    }

    @GetMapping("/create/{restaurantId}")
    public String createForm(@PathVariable Long restaurantId, Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        Restaurant restaurant = restaurantService.findById(restaurantId).orElseThrow();
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menuItems", menuService.findByRestaurant(restaurantId));
        if (userDetails != null) {
            userService.findByEmail(userDetails.getUsername()).ifPresent(u -> model.addAttribute("customer", u));
        }
        return "orders/create";
    }

    @PostMapping("/create/{restaurantId}")
    public String createOrder(@PathVariable Long restaurantId,
                              @AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam Map<String, String> params,
                              @RequestParam String deliveryAddress,
                              @RequestParam(required = false) String city,
                              @RequestParam(required = false) String area,
                              @RequestParam(required = false) String pincode,
                              @RequestParam String paymentMethod,
                              @RequestParam(required = false) String notes,
                              RedirectAttributes ra) {
        User customer = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        Restaurant restaurant = restaurantService.findById(restaurantId).orElseThrow();

        List<OrderService.OrderItemRequest> items = new ArrayList<>();
        for (String key : params.keySet()) {
            if (key.startsWith("qty_")) {
                try {
                    Long menuItemId = Long.parseLong(key.substring(4));
                    int qty = Integer.parseInt(params.get(key));
                    if (qty > 0) {
                        OrderService.OrderItemRequest req = new OrderService.OrderItemRequest();
                        req.setMenuItemId(menuItemId);
                        req.setQuantity(qty);
                        items.add(req);
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        if (items.isEmpty()) {
            ra.addFlashAttribute("error", "Please select at least one item");
            return "redirect:/orders/create/" + restaurantId;
        }

        Order order = orderService.createOrder(customer, restaurant, deliveryAddress,
                city, area, pincode, paymentMethod, notes, items);
        ra.addFlashAttribute("success", "Order placed successfully! Order ID: " + order.getId() +
                ". Restaurant and delivery partners have been notified.");
        return "redirect:/orders/" + order.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        model.addAttribute("order", order);
        deliveryService.findByOrderId(id).ifPresent(a -> model.addAttribute("assignment", a));
        return "orders/detail";
    }

    @GetMapping("/{id}/track")
    public String track(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        model.addAttribute("order", order);
        deliveryService.findByOrderId(id).ifPresent(a -> model.addAttribute("assignment", a));
        return "orders/track";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status,
                               RedirectAttributes ra) {
        orderService.updateStatus(id, status);
        ra.addFlashAttribute("success", "Status updated to " + status);
        return "redirect:/orders/" + id;
    }
}
