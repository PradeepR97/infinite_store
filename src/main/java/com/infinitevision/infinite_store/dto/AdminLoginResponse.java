package com.infinitevision.infinite_store.dto;

import lombok.Data;
public class AdminLoginResponse {

    private String message;
    private boolean success;

    public AdminLoginResponse(String message, boolean success) {
        this.message = message;
        this.success = success;
    }

    // getters
}

