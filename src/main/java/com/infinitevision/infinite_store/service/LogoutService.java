package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.UserSession;
import com.infinitevision.infinite_store.repository.UserSessionRepository;
import com.infinitevision.infinite_store.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogoutService {

    private final UserSessionRepository userSessionRepository;
    private final JwtService jwtService;

    public void logout(String token) {

        Long userId = jwtService.extractUserId(token);
        String phone = jwtService.extractPhoneNumber(token);
        LocalDateTime loginTime = jwtService.extractIssuedAt(token);

        log.info("Initiating logout for userId={} with phone={}", userId, phone);

        UserSession session = userSessionRepository
                .findByUserIdAndActiveTrue(userId)
                .orElseGet(() -> {
                    log.warn("No active session found for user {}. Creating a new session record.", userId);
                    return UserSession.builder()
                            .userId(userId)
                            .phoneNumber(phone)
                            .loginTime(loginTime)
                            .active(true)
                            .build();
                });

        session.setLogoutTime(LocalDateTime.now());
        session.setActive(false);

        userSessionRepository.save(session);
        log.info("User {} logged out successfully at {}", userId, session.getLogoutTime());
    }
}
