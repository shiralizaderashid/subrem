package com.subrem.subrem_backend.repository;

import com.subrem.subrem_backend.entity.SplitCost;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SplitCostRepository extends JpaRepository<SplitCost, Long> {
    List<SplitCost> findBySubscriptionId(Long subscriptionId);
}
