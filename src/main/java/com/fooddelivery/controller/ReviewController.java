package com.fooddelivery.controller;

import com.fooddelivery.model.Order;
import com.fooddelivery.model.Review;
import com.fooddelivery.model.User;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.ReviewService;
import com.fooddelivery.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final OrderService orderService;
    private final UserService userService;
    private final RestaurantService restaurantService;

    public ReviewController(ReviewService reviewService, OrderService orderService,
                            UserService userService, RestaurantService restaurantService) {
        this.reviewService = reviewService;
        this.orderService = orderService;
        this.userService = userService;
        this.restaurantService = restaurantService;
    }

    @GetMapping("/add/{orderId}")
    public String addForm(@PathVariable Long orderId, Model model) {
        Order order = orderService.findById(orderId).orElseThrow();
        model.addAttribute("order", order);
        model.addAttribute("review", new Review());
        return "reviews/add";
    }

    @PostMapping("/add/{orderId}")
    public String submit(@PathVariable Long orderId,
                         @AuthenticationPrincipal UserDetails userDetails,
                         @RequestParam Integer rating,
                         @RequestParam String comment,
                         RedirectAttributes ra) {
        User customer = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        Order order = orderService.findById(orderId).orElseThrow();

        Review review = new Review();
        review.setOrder(order);
        review.setCustomer(customer);
        review.setRestaurant(order.getRestaurant());
        review.setRating(rating);
        review.setComment(comment);
        reviewService.save(review);

        // Simple rating update
        var restaurant = order.getRestaurant();
        var reviews = reviewService.findByRestaurant(restaurant.getId());
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0);
        restaurant.setRating(Math.round(avg * 10.0) / 10.0);
        restaurantService.save(restaurant);

        ra.addFlashAttribute("success", "Thank you for your review!");
        return "redirect:/orders/" + orderId;
    }
}
