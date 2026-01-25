package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.User;
import com.infinitevision.infinite_store.domain.model.enums.UserOtp;
import com.infinitevision.infinite_store.dto.CreateUserRequestDTO;
import com.infinitevision.infinite_store.exception.OtpException;
import com.infinitevision.infinite_store.repository.UserOtpRepository;
import com.infinitevision.infinite_store.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserOtpRepository userOtpRepository;


    @Transactional
    public Long createUserFromPhone(String phoneNumber, CreateUserRequestDTO dto) {

        // 1️⃣ Check if user already exists
        User existingUser = userRepository.findByPhoneNumber(phoneNumber).orElse(null);
        if (existingUser != null) {
            existingUser.setName(dto.getName());
            existingUser.setUpdatedAt(LocalDateTime.now());
            userRepository.save(existingUser);

            log.info("Existing user updated. userId={}", existingUser.getId());
            return existingUser.getId();
        }

        // 2️⃣ Create new user
        User newUser = new User();
        newUser.setPhoneNumber(phoneNumber);
        newUser.setName(dto.getName());
        newUser.setOnboardingCompleted(false);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setCreatedBy("SYSTEM");

        User savedUser = userRepository.save(newUser);
        log.info("New user created. userId={}", savedUser.getId());

        // 3️⃣ Find latest OTP for this phone
        UserOtp latestOtp = userOtpRepository
                .findTopByPhoneNumberOrderByCreatedAtDesc(phoneNumber)
                .orElseThrow(() -> new OtpException("OTP not found for phone " + phoneNumber));

        // 4️⃣ Link OTP with user
        latestOtp.setUser(savedUser);
        latestOtp.setUpdatedAt(LocalDateTime.now());
        userOtpRepository.save(latestOtp);

        log.info("OTP linked to user successfully. userId={}", savedUser.getId());

        return savedUser.getId();
    }
}
