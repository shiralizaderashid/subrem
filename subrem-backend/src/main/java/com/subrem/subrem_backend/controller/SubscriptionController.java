package com.subrem.subrem_backend.controller;

import com.subrem.subrem_backend.dto.SubscriptionRequest;
import com.subrem.subrem_backend.dto.SubscriptionResponse;
import com.subrem.subrem_backend.entity.User;
import com.subrem.subrem_backend.security.CustomUserDetails;
import com.subrem.subrem_backend.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    private static User currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (auth instanceof CustomUserDetails details) {
            return details.getUser();
        }
        throw new RuntimeException("Not authenticated");
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionResponse>> list(@AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails != null ? userDetails.getUser() : currentUser();
        return ResponseEntity.ok(subscriptionService.findAllByUser(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> getById(@PathVariable Long id,
                                                        @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails != null ? userDetails.getUser() : currentUser();
        return ResponseEntity.ok(subscriptionService.findById(id, user));
    }

    @PostMapping
    public ResponseEntity<SubscriptionResponse> create(@Valid @RequestBody SubscriptionRequest request,
                                                       @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails != null ? userDetails.getUser() : currentUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.create(request, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody SubscriptionRequest request,
                                                       @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails != null ? userDetails.getUser() : currentUser();
        return ResponseEntity.ok(subscriptionService.update(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails != null ? userDetails.getUser() : currentUser();
        subscriptionService.delete(id, user);
        return ResponseEntity.noContent().build();
    }
}
