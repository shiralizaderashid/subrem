package com.subrem.subrem_backend.controller;

import com.subrem.subrem_backend.dto.SplitCostRequest;
import com.subrem.subrem_backend.dto.SplitCostResponse;
import com.subrem.subrem_backend.entity.User;
import com.subrem.subrem_backend.security.CustomUserDetails;
import com.subrem.subrem_backend.service.SplitCostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions/{subscriptionId}/split-costs")
@RequiredArgsConstructor
public class SplitCostController {

    private final SplitCostService splitCostService;

    private static User currentUser(CustomUserDetails userDetails) {
        if (userDetails != null) return userDetails.getUser();
        throw new RuntimeException("Not authenticated");
    }

    @GetMapping
    public ResponseEntity<List<SplitCostResponse>> list(@PathVariable Long subscriptionId,
                                                         @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(splitCostService.findBySubscriptionId(subscriptionId, currentUser(userDetails)));
    }

    @PostMapping
    public ResponseEntity<SplitCostResponse> create(@PathVariable Long subscriptionId,
                                                     @Valid @RequestBody SplitCostRequest request,
                                                     @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(splitCostService.create(subscriptionId, request, currentUser(userDetails)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SplitCostResponse> update(@PathVariable Long subscriptionId,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody SplitCostRequest request,
                                                     @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(splitCostService.update(subscriptionId, id, request, currentUser(userDetails)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long subscriptionId,
                                       @PathVariable Long id,
                                       @AuthenticationPrincipal CustomUserDetails userDetails) {
        splitCostService.delete(subscriptionId, id, currentUser(userDetails));
        return ResponseEntity.noContent().build();
    }
}
