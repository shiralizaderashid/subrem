package com.subrem.subrem_backend.repository;

import com.subrem.subrem_backend.entity.CustomReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomReminderRepository extends JpaRepository<CustomReminder, Long> {
    List<CustomReminder> findBySubscriptionId(Long subscriptionId);
}
