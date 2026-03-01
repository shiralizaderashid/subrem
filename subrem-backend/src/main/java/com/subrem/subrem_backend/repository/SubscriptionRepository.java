package com.subrem.subrem_backend.repository;

import com.subrem.subrem_backend.entity.Subscription;
import com.subrem.subrem_backend.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserId(Long userId);

    List<Subscription> findByStatus(SubscriptionStatus status);
}
