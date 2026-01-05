package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.User;
import com.infinitevision.infinite_store.repository.AddressRepository;
import com.infinitevision.infinite_store.repository.CartRepository;
import com.infinitevision.infinite_store.repository.UserOtpRepository;
import com.infinitevision.infinite_store.repository.UserRepository;
import com.infinitevision.infinite_store.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeleteAccountService {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserOtpRepository userOtpRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;

    @Transactional
    public void deleteUserAccount(String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtService.extractUserId(token);
        if (userId == null) {
            throw new RuntimeException("Invalid token");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userOtpRepository.deleteByUserId(userId);
        log.info("Deleted OTP records for user {}", userId);

        cartRepository.deleteByUserId(userId);
        log.info("Deleted cart records for user {}", userId);

        addressRepository.deleteByUserId(userId);
        log.info("Deleted address records for user {}", userId);

        userRepository.delete(user);
        log.info("Deleted user account successfully. userId={}", userId);
    }
}
