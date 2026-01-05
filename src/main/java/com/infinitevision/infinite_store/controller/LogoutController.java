package com.infinitevision.infinite_store.controller;

import com.infinitevision.infinite_store.dto.ApiResponse;
import com.infinitevision.infinite_store.security.JwtService;
import com.infinitevision.infinite_store.service.LogoutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class LogoutController {

    private final JwtService jwtService;
    private final LogoutService logoutService;

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(
            @RequestHeader("Authorization") String token) {

        log.info("Received logout request");

        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            Long userId = jwtService.extractUserId(token);
            log.info("Logging out userId={}", userId);

            logoutService.logout(token);

            log.info("Logout successful for userId={}", userId);
            return ResponseEntity.ok(ApiResponse.success("Logout successful", null));

        } catch (Exception e) {
            log.error("Logout failed: {}", e.getMessage(), e);

            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Logout failed: " + e.getMessage(), 500));
        }
        }
}
