package com.fooddelivery.controller;

import com.fooddelivery.model.Restaurant;
import com.fooddelivery.service.MenuService;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final MenuService menuService;
    private final ReviewService reviewService;

    public RestaurantController(RestaurantService restaurantService, MenuService menuService,
                                ReviewService reviewService) {
        this.restaurantService = restaurantService;
        this.menuService = menuService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String list(Model model, @RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            model.addAttribute("restaurants", restaurantService.searchByName(q));
        } else {
            model.addAttribute("restaurants", restaurantService.findAllActive());
        }
        return "restaurants/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Restaurant restaurant = restaurantService.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menuItems", menuService.findByRestaurant(id));
        model.addAttribute("categories", menuService.findCategoriesByRestaurant(id));
        model.addAttribute("reviews", reviewService.findByRestaurant(id));
        return "restaurants/detail";
    }
}
