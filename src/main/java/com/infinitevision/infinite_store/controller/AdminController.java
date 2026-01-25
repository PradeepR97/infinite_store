package com.infinitevision.infinite_store.controller;

import com.infinitevision.infinite_store.dto.AdminLoginRequest;
import com.infinitevision.infinite_store.dto.AdminLoginResponse;
import com.infinitevision.infinite_store.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {


    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "Admin@123";

        @PostMapping("/login")
        public ResponseEntity<ApiResponse<String>> login(
                @RequestBody AdminLoginRequest request) {

            if (ADMIN_EMAIL.equals(request.getEmail()) &&
                    ADMIN_PASSWORD.equals(request.getPassword())) {

                return ResponseEntity.ok(
                        ApiResponse.success("Admin login successful", "LOGIN_OK")
                );
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure("Invalid email or password", 401));
        }
    }




