package com.subrem.subrem_backend.service;

import com.subrem.subrem_backend.entity.NotificationLog;
import com.subrem.subrem_backend.enums.NotificationStatus;
import com.subrem.subrem_backend.enums.NotificationType;
import com.subrem.subrem_backend.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Pops notification tasks from Redis queue and sends email (push/SMS stubbed).
 */
@Service
@ConditionalOnBean(StringRedisTemplate.class)
@RequiredArgsConstructor
@Slf4j
public class NotificationProcessorService {

    private static final String NOTIFICATION_QUEUE = "notification:queue";

    private final StringRedisTemplate redisTemplate;
    private final NotificationLogRepository notificationLogRepository;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Scheduled(fixedDelayString = "${app.notification.processor-interval-ms:5000}")
    public void processQueue() {
        String logIdStr = redisTemplate.opsForList().rightPop(NOTIFICATION_QUEUE);
        if (logIdStr == null) return;

        try {
            Long logId = Long.parseLong(logIdStr);
            Optional<NotificationLog> opt = notificationLogRepository.findById(logId);
            if (opt.isEmpty() || opt.get().getStatus() != NotificationStatus.PENDING) {
                return;
            }
            sendNotification(opt.get());
        } catch (Exception e) {
            log.warn("Failed to process notification log {}: {}", logIdStr, e.getMessage());
        }
    }

    @Transactional
    protected void sendNotification(NotificationLog notificationLog) {
        try {
            if (notificationLog.getType() == NotificationType.EMAIL) {
                sendEmail(notificationLog);
            } else if (notificationLog.getType() == NotificationType.PUSH || notificationLog.getType() == NotificationType.SMS) {
                log.debug("Push/SMS not implemented, marking as SENT for log id={}", notificationLog.getId());
            }
            notificationLog.setStatus(NotificationStatus.SENT);
            notificationLogRepository.save(notificationLog);
        } catch (Exception e) {
            log.error("Send failed for log id={}: {}", notificationLog.getId(), e.getMessage());
            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLogRepository.save(notificationLog);
        }
    }

    private void sendEmail(NotificationLog notificationLog) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(fromEmail != null ? fromEmail : "noreply@subrem.app");
        msg.setTo(notificationLog.getUser().getEmail());
        msg.setSubject("Subscription reminder: " + (notificationLog.getSubscription() != null ? notificationLog.getSubscription().getName() : "Upcoming"));
        msg.setText(buildEmailBody(notificationLog));
        mailSender.send(msg);
    }

    private String buildEmailBody(NotificationLog notificationLog) {
        var sub = notificationLog.getSubscription();
        if (sub == null) return "You have an upcoming subscription event.";
        return String.format(
                "Reminder: %s - next billing %s. Amount: %s %s.",
                sub.getName(),
                sub.getNextBillingDate() != null ? sub.getNextBillingDate() : "N/A",
                sub.getAmount() != null ? sub.getAmount() : "",
                sub.getCurrency() != null ? sub.getCurrency() : ""
        );
    }
}
