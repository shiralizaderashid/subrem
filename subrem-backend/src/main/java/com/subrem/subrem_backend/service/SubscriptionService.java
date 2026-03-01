package com.subrem.subrem_backend.service;

import com.subrem.subrem_backend.dto.*;
import com.subrem.subrem_backend.entity.Card;
import com.subrem.subrem_backend.enums.SubscriptionStatus;
import com.subrem.subrem_backend.entity.CustomReminder;
import com.subrem.subrem_backend.entity.Subscription;
import com.subrem.subrem_backend.entity.User;
import com.subrem.subrem_backend.repository.CardRepository;
import com.subrem.subrem_backend.repository.CustomReminderRepository;
import com.subrem.subrem_backend.repository.SplitCostRepository;
import com.subrem.subrem_backend.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CardRepository cardRepository;
    private final CustomReminderRepository customReminderRepository;
    private final SplitCostRepository splitCostRepository;

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> findAllByUser(User user) {
        return subscriptionRepository.findByUserId(user.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse findById(Long id, User user) {
        Subscription sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        if (!sub.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Subscription not found");
        }
        return toResponse(sub);
    }

    @Transactional
    public SubscriptionResponse create(SubscriptionRequest request, User user) {
        Subscription sub = Subscription.builder()
                .user(user)
                .name(request.getName())
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : user.getDefaultCurrency())
                .billingCycleMonths(request.getBillingCycleMonths())
                .nextBillingDate(request.getNextBillingDate())
                .isTrial(request.isTrial())
                .trialEndDate(request.getTrialEndDate())
                .status(request.getStatus() != null ? request.getStatus() : SubscriptionStatus.ACTIVE)
                .build();
        if (request.getCardId() != null) {
            Card card = cardRepository.findById(request.getCardId())
                    .filter(c -> c.getUser().getId().equals(user.getId()))
                    .orElse(null);
            sub.setCard(card);
        }
        sub = subscriptionRepository.save(sub);
        return toResponse(sub);
    }

    @Transactional
    public SubscriptionResponse update(Long id, SubscriptionRequest request, User user) {
        Subscription sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        if (!sub.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Subscription not found");
        }
        sub.setName(request.getName());
        sub.setAmount(request.getAmount());
        if (request.getCurrency() != null) sub.setCurrency(request.getCurrency());
        sub.setBillingCycleMonths(request.getBillingCycleMonths());
        sub.setNextBillingDate(request.getNextBillingDate());
        sub.setTrial(request.isTrial());
        sub.setTrialEndDate(request.getTrialEndDate());
        if (request.getStatus() != null) sub.setStatus(request.getStatus());
        if (request.getCardId() != null) {
            Card card = cardRepository.findById(request.getCardId())
                    .filter(c -> c.getUser().getId().equals(user.getId()))
                    .orElse(null);
            sub.setCard(card);
        } else {
            sub.setCard(null);
        }
        sub = subscriptionRepository.save(sub);
        return toResponse(sub);
    }

    @Transactional
    public void delete(Long id, User user) {
        Subscription sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        if (!sub.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Subscription not found");
        }
        subscriptionRepository.delete(sub);
    }

    private SubscriptionResponse toResponse(Subscription sub) {
        List<CustomReminderResponse> reminders = customReminderRepository.findBySubscriptionId(sub.getId()).stream()
                .map(r -> CustomReminderResponse.builder()
                        .id(r.getId())
                        .daysBefore(r.getDaysBefore())
                        .type(r.getType())
                        .build())
                .collect(Collectors.toList());
        List<SplitCostResponse> splitCosts = splitCostRepository.findBySubscriptionId(sub.getId()).stream()
                .map(s -> SplitCostResponse.builder()
                        .id(s.getId())
                        .friendName(s.getFriendName())
                        .splitAmount(s.getSplitAmount())
                        .build())
                .collect(Collectors.toList());
        return SubscriptionResponse.builder()
                .id(sub.getId())
                .name(sub.getName())
                .amount(sub.getAmount())
                .currency(sub.getCurrency())
                .billingCycleMonths(sub.getBillingCycleMonths())
                .nextBillingDate(sub.getNextBillingDate())
                .trial(sub.isTrial())
                .trialEndDate(sub.getTrialEndDate())
                .cardId(sub.getCard() != null ? sub.getCard().getId() : null)
                .cardLastFour(sub.getCard() != null ? sub.getCard().getLastFour() : null)
                .status(sub.getStatus())
                .createdAt(sub.getCreatedAt())
                .reminders(reminders)
                .splitCosts(splitCosts)
                .build();
    }
}
