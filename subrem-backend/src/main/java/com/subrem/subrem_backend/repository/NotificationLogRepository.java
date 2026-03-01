package com.subrem.subrem_backend.repository;

import com.subrem.subrem_backend.entity.NotificationLog;
import com.subrem.subrem_backend.enums.NotificationStatus;
import com.subrem.subrem_backend.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByUserId(Long userId);

    List<NotificationLog> findBySubscription_Id(Long subscriptionId);

    boolean existsBySubscription_IdAndTypeAndScheduledDateAndStatusIn(
            Long subscriptionId, NotificationType type, LocalDateTime scheduledDate, List<NotificationStatus> statuses);
}
