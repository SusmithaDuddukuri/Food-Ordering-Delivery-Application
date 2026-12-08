package com.fooddelivery.controller;

import com.fooddelivery.model.DeliveryAssignment;
import com.fooddelivery.model.DeliveryPartner;
import com.fooddelivery.model.User;
import com.fooddelivery.service.DeliveryService;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.service.UserService;
import com.fooddelivery.util.DeliveryStatus;
import com.fooddelivery.util.OrderStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final OrderService orderService;
    private final UserService userService;

    public DeliveryController(DeliveryService deliveryService, OrderService orderService, UserService userService) {
        this.deliveryService = deliveryService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/partners")
    public String partners(Model model) {
        model.addAttribute("partners", deliveryService.findAllPartners());
        return "delivery/partners";
    }

    @GetMapping("/assignments")
    public String assignments(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("readyOrders", orderService.findByStatus(OrderStatus.READY));
        model.addAttribute("outForDelivery", orderService.findByStatus(OrderStatus.OUT_FOR_DELIVERY));
        model.addAttribute("partners", deliveryService.findAvailablePartners());
        model.addAttribute("allPartners", deliveryService.findAllPartners());

        // If logged in as delivery partner, show their assignments
        if (userDetails != null) {
            User user = userService.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null) {
                deliveryService.findPartnerByUserId(user.getId()).ifPresent(p -> {
                    model.addAttribute("myPartner", p);
                    model.addAttribute("myAssignments", deliveryService.findByPartner(p.getId()));
                });
            }
        }
        return "delivery/assignments";
    }

    @PostMapping("/assign")
    public String assign(@RequestParam Long orderId, @RequestParam Long partnerId,
                         RedirectAttributes ra) {
        try {
            deliveryService.assignDelivery(orderId, partnerId);
            ra.addFlashAttribute("success", "Delivery partner assigned successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/delivery/assignments";
    }

    @PostMapping("/status/{assignmentId}")
    public String updateStatus(@PathVariable Long assignmentId,
                               @RequestParam DeliveryStatus status,
                               RedirectAttributes ra) {
        try {
            deliveryService.updateDeliveryStatus(assignmentId, status);
            ra.addFlashAttribute("success", "Delivery status updated to " + status);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/delivery/assignments";
    }
}
