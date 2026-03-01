package com.subrem.subrem_backend.service;

import com.subrem.subrem_backend.dto.SplitCostRequest;
import com.subrem.subrem_backend.dto.SplitCostResponse;
import com.subrem.subrem_backend.entity.SplitCost;
import com.subrem.subrem_backend.entity.Subscription;
import com.subrem.subrem_backend.entity.User;
import com.subrem.subrem_backend.repository.SplitCostRepository;
import com.subrem.subrem_backend.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SplitCostService {

    private final SplitCostRepository splitCostRepository;
    private final SubscriptionRepository subscriptionRepository;

    private Subscription ensureSubscriptionBelongsToUser(Long subscriptionId, User user) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        if (!sub.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Subscription not found");
        }
        return sub;
    }

    @Transactional(readOnly = true)
    public List<SplitCostResponse> findBySubscriptionId(Long subscriptionId, User user) {
        ensureSubscriptionBelongsToUser(subscriptionId, user);
        return splitCostRepository.findBySubscriptionId(subscriptionId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public SplitCostResponse create(Long subscriptionId, SplitCostRequest request, User user) {
        Subscription sub = ensureSubscriptionBelongsToUser(subscriptionId, user);
        SplitCost cost = SplitCost.builder()
                .subscription(sub)
                .friendName(request.getFriendName())
                .splitAmount(request.getSplitAmount())
                .build();
        cost = splitCostRepository.save(cost);
        return toResponse(cost);
    }

    @Transactional
    public SplitCostResponse update(Long subscriptionId, Long id, SplitCostRequest request, User user) {
        Subscription sub = ensureSubscriptionBelongsToUser(subscriptionId, user);
        SplitCost cost = splitCostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Split cost not found"));
        if (!cost.getSubscription().getId().equals(subscriptionId)) {
            throw new RuntimeException("Split cost not found");
        }
        cost.setFriendName(request.getFriendName());
        cost.setSplitAmount(request.getSplitAmount());
        cost = splitCostRepository.save(cost);
        return toResponse(cost);
    }

    @Transactional
    public void delete(Long subscriptionId, Long id, User user) {
        Subscription sub = ensureSubscriptionBelongsToUser(subscriptionId, user);
        SplitCost cost = splitCostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Split cost not found"));
        if (!cost.getSubscription().getId().equals(subscriptionId)) {
            throw new RuntimeException("Split cost not found");
        }
        splitCostRepository.delete(cost);
    }

    private SplitCostResponse toResponse(SplitCost s) {
        return SplitCostResponse.builder()
                .id(s.getId())
                .friendName(s.getFriendName())
                .splitAmount(s.getSplitAmount())
                .build();
    }
}
