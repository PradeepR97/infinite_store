package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.User;
import com.infinitevision.infinite_store.repository.*;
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
    private final CartItemRepository cartItemRepository;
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

        // ✅ 1. Delete cart + cart items safely
        cartRepository.findByUser(user).ifPresent(cart -> {
            cartItemRepository.deleteByCart(cart);
            log.info("Deleted cart items for cart {}", cart.getId());

            cartRepository.delete(cart);
            log.info("Deleted cart {}", cart.getId());
        });

        // ✅ 2. Delete addresses
        addressRepository.deleteByUserId(userId);
        log.info("Deleted addresses for user {}", userId);

        // ✅ 3. Delete OTPs
        userOtpRepository.deleteByUserId(userId);
        log.info("Deleted OTP records for user {}", userId);

        // ✅ 4. Delete user
        userRepository.delete(user);
        log.info("Deleted user account successfully. userId={}", userId);
    }
}
