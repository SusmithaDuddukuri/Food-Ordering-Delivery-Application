package com.fooddelivery.repository;

import com.fooddelivery.model.DeliveryPartner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    List<DeliveryPartner> findByIsAvailableTrue();
    Optional<DeliveryPartner> findByUserId(Long userId);
}
