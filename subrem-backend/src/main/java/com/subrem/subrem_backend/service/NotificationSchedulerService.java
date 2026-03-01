package com.subrem.subrem_backend.service;

import com.subrem.subrem_backend.entity.CustomReminder;
import com.subrem.subrem_backend.entity.NotificationLog;
import com.subrem.subrem_backend.entity.Subscription;
import com.subrem.subrem_backend.entity.User;
import com.subrem.subrem_backend.enums.NotificationStatus;
import com.subrem.subrem_backend.enums.SubscriptionStatus;
import com.subrem.subrem_backend.repository.CustomReminderRepository;
import com.subrem.subrem_backend.repository.NotificationLogRepository;
import com.subrem.subrem_backend.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Runs periodically to create notification logs for upcoming billing/trial dates
 * and push them to the Redis queue for sending.
 */
@Service
@ConditionalOnBean(StringRedisTemplate.class)
@RequiredArgsConstructor
@Slf4j
public class NotificationSchedulerService {

    private static final String NOTIFICATION_QUEUE = "notification:queue";

    private final SubscriptionRepository subscriptionRepository;
    private final CustomReminderRepository customReminderRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final StringRedisTemplate redisTemplate;

    @Scheduled(fixedDelayString = "${app.notification.scheduler-interval-ms:60000}")
    @Transactional
    public void scheduleDueReminders() {
        LocalDate today = LocalDate.now();
        List<Subscription> active = subscriptionRepository.findByStatus(SubscriptionStatus.ACTIVE);

        for (Subscription sub : active) {
            User user = sub.getUser();
            List<CustomReminder> reminders = customReminderRepository.findBySubscriptionId(sub.getId());

            scheduleForDate(sub, user, reminders, sub.getNextBillingDate(), today, false);
            if (sub.isTrial() && sub.getTrialEndDate() != null) {
                scheduleForDate(sub, user, reminders, sub.getTrialEndDate(), today, true);
            }
        }
    }

    private void scheduleForDate(Subscription sub, User user, List<CustomReminder> reminders,
                                 LocalDate targetDate, LocalDate today, boolean trialEnd) {
        if (targetDate == null) return;

        for (CustomReminder r : reminders) {
            LocalDate sendOn = targetDate.minusDays(r.getDaysBefore());
            if (!sendOn.isAfter(today)) {
                LocalDateTime scheduledAt = LocalDateTime.of(sendOn, LocalTime.of(9, 0));
                if (notificationLogRepository.existsBySubscription_IdAndTypeAndScheduledDateAndStatusIn(
                        sub.getId(), r.getType(), scheduledAt, List.of(NotificationStatus.PENDING, NotificationStatus.SENT))) {
                    continue;
                }
                NotificationLog notificationLog = NotificationLog.builder()
                        .user(user)
                        .subscription(sub)
                        .type(r.getType())
                        .status(NotificationStatus.PENDING)
                        .scheduledDate(scheduledAt)
                        .build();
                notificationLog = notificationLogRepository.save(notificationLog);
                redisTemplate.opsForList().leftPush(NOTIFICATION_QUEUE, String.valueOf(notificationLog.getId()));
                log.info("Enqueued notification log id={} for subscription {} type {}", notificationLog.getId(), sub.getId(), r.getType());
            }
        }
    }
}
