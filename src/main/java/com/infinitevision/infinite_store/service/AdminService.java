package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.Admin;
import com.infinitevision.infinite_store.dto.AdminLoginRequest;
import com.infinitevision.infinite_store.dto.AdminLoginResponse;
import com.infinitevision.infinite_store.repository.AdminRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public AdminLoginResponse login(AdminLoginRequest request) {

        Admin admin = adminRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!admin.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return new AdminLoginResponse("Login successful", true);
    }
}

