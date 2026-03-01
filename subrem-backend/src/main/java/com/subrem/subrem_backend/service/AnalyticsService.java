package com.subrem.subrem_backend.service;

import com.subrem.subrem_backend.dto.*;
import com.subrem.subrem_backend.entity.Subscription;
import com.subrem.subrem_backend.enums.SubscriptionStatus;
import com.subrem.subrem_backend.entity.User;
import com.subrem.subrem_backend.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final SubscriptionRepository subscriptionRepository;
    private final CurrencyConverterService currencyConverterService;

    @Transactional(readOnly = true)
    public AnalyticsSummaryResponse getSummary(User user) {
        String defaultCurrency = user.getDefaultCurrency() != null ? user.getDefaultCurrency() : "USD";
        List<Subscription> subscriptions = subscriptionRepository.findByUserId(user.getId()).stream()
                .filter(s -> s.getStatus() == SubscriptionStatus.ACTIVE)
                .collect(Collectors.toList());

        BigDecimal totalMonthly = BigDecimal.ZERO;
        List<SubscriptionSummaryItem> bySubscription = new ArrayList<>();
        for (Subscription s : subscriptions) {
            int months = Math.max(1, s.getBillingCycleMonths());
            BigDecimal amountInCycle = s.getAmount() != null ? s.getAmount() : BigDecimal.ZERO;
            BigDecimal monthlyAmount = amountInCycle.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
            BigDecimal inDefault = currencyConverterService.convert(monthlyAmount, s.getCurrency(), defaultCurrency);
            totalMonthly = totalMonthly.add(inDefault);
            bySubscription.add(SubscriptionSummaryItem.builder()
                    .subscriptionId(s.getId())
                    .name(s.getName())
                    .amountInDefaultCurrency(inDefault)
                    .originalCurrency(s.getCurrency())
                    .billingCycleMonths(s.getBillingCycleMonths())
                    .build());
        }

        LocalDate now = LocalDate.now();
        LocalDate in30 = now.plusDays(30);
        List<UpcomingItem> upcoming = new ArrayList<>();
        for (Subscription s : subscriptions) {
            if (s.getTrialEndDate() != null && !s.getTrialEndDate().isBefore(now) && !s.getTrialEndDate().isAfter(in30)) {
                upcoming.add(UpcomingItem.builder()
                        .subscriptionId(s.getId())
                        .subscriptionName(s.getName())
                        .date(s.getTrialEndDate())
                        .trialEnd(true)
                        .build());
            }
            if (s.getNextBillingDate() != null && !s.getNextBillingDate().isBefore(now) && !s.getNextBillingDate().isAfter(in30)) {
                upcoming.add(UpcomingItem.builder()
                        .subscriptionId(s.getId())
                        .subscriptionName(s.getName())
                        .date(s.getNextBillingDate())
                        .trialEnd(false)
                        .build());
            }
        }
        upcoming.sort((a, b) -> a.getDate().compareTo(b.getDate()));

        return AnalyticsSummaryResponse.builder()
                .totalMonthlyInDefaultCurrency(totalMonthly)
                .defaultCurrency(defaultCurrency)
                .bySubscription(bySubscription)
                .upcoming(upcoming)
                .build();
    }
}
