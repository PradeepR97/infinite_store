package com.infinitevision.infinite_store.controller;

import com.infinitevision.infinite_store.service.DeleteAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Slf4j
public class DeleteAccountController {

    private final DeleteAccountService deleteAccountService;

    @DeleteMapping("/delete-account")
    public ResponseEntity<?> deleteAccount(
            @RequestHeader("Authorization") String authHeader) {

        log.info("Received request to delete account");

        try {
            deleteAccountService.deleteUserAccount(authHeader);
            log.info("Account deleted successfully");
            return ResponseEntity.ok("Account deleted successfully");
        } catch (Exception e) {
            log.error("Failed to delete account: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Failed to delete account");
        }
    }
}
