package com.fooddelivery.service;

import com.fooddelivery.model.*;
import com.fooddelivery.repository.DeliveryAssignmentRepository;
import com.fooddelivery.repository.DeliveryPartnerRepository;
import com.fooddelivery.util.DeliveryStatus;
import com.fooddelivery.util.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {

    private final DeliveryPartnerRepository partnerRepository;
    private final DeliveryAssignmentRepository assignmentRepository;
    private final OrderService orderService;

    public DeliveryService(DeliveryPartnerRepository partnerRepository,
                           DeliveryAssignmentRepository assignmentRepository,
                           OrderService orderService) {
        this.partnerRepository = partnerRepository;
        this.assignmentRepository = assignmentRepository;
        this.orderService = orderService;
    }

    public List<DeliveryPartner> findAvailablePartners() {
        return partnerRepository.findByIsAvailableTrue();
    }

    public List<DeliveryPartner> findAllPartners() {
        return partnerRepository.findAll();
    }

    public Optional<DeliveryPartner> findPartnerById(Long id) {
        return partnerRepository.findById(id);
    }

    public Optional<DeliveryPartner> findPartnerByUserId(Long userId) {
        return partnerRepository.findByUserId(userId);
    }

    @Transactional
    public DeliveryPartner savePartner(DeliveryPartner partner) {
        return partnerRepository.save(partner);
    }

    @Transactional
    public DeliveryAssignment assignDelivery(Long orderId, Long partnerId) {
        Order order = orderService.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        DeliveryPartner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new RuntimeException("Partner not found"));

        DeliveryAssignment assignment = new DeliveryAssignment();
        assignment.setOrder(order);
        assignment.setDeliveryPartner(partner);
        assignment.setStatus(DeliveryStatus.ASSIGNED);
        assignment.setAssignedAt(LocalDateTime.now());

        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        orderService.save(order);
        partner.setAvailable(false);
        partnerRepository.save(partner);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public DeliveryAssignment updateDeliveryStatus(Long assignmentId, DeliveryStatus status) {
        DeliveryAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        assignment.setStatus(status);

        if (status == DeliveryStatus.PICKED_UP) {
            assignment.setPickedUpAt(LocalDateTime.now());
        } else if (status == DeliveryStatus.DELIVERED) {
            assignment.setDeliveredAt(LocalDateTime.now());
            Order order = assignment.getOrder();
            order.setStatus(OrderStatus.DELIVERED);
            orderService.save(order);
            DeliveryPartner partner = assignment.getDeliveryPartner();
            if (partner != null) {
                partner.setAvailable(true);
                partnerRepository.save(partner);
            }
        }
        return assignmentRepository.save(assignment);
    }

    public Optional<DeliveryAssignment> findByOrderId(Long orderId) {
        return assignmentRepository.findByOrderId(orderId);
    }

    public List<DeliveryAssignment> findByPartner(Long partnerId) {
        return assignmentRepository.findByDeliveryPartnerId(partnerId);
    }
}
