package com.infinitevision.infinite_store.controller;

import com.infinitevision.infinite_store.dto.*;
import com.infinitevision.infinite_store.service.AddressService;
import com.infinitevision.infinite_store.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final JwtService jwtService;


    @PostMapping("/add")
    public ResponseEntity<ApiResponse<AddressResponseDTO>> addAddress(
            @RequestHeader(value = "Authorization", required = true) String authHeader,
            @Valid @RequestBody AddAddressRequestDTO request) {

        log.info("POST /api/address/add called");

        if (!authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.failure("Invalid Authorization header", 401));
        }

        String token = authHeader.substring(7);


        Long tokenUserId = jwtService.extractUserId(token);


        if (request.getUserId() != null && !tokenUserId.equals(request.getUserId())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.failure("Unauthorized access", 403));
        }

        AddressResponseDTO response = addressService.addAddress(token, request);

        return ResponseEntity.ok(ApiResponse.success("Address added successfully", response));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<List<AddressResponseDTO>>> getAddressByUserId(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long userId) {

        log.info("GET /api/address/{} called", userId);

        if (!authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.failure("Invalid Authorization header", 401));
        }

        String token = authHeader.substring(7);

        Long tokenUserId = jwtService.extractUserId(token);


        if (!tokenUserId.equals(userId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.failure("Unauthorized access", 403));
        }

        List<AddressResponseDTO> addresses =
                addressService.getAddressesByUserId(token, userId);

        return ResponseEntity.ok(
                ApiResponse.success("Addresses fetched successfully", addresses)
        );
    }
    @PutMapping("/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponseDTO>> updateAddress(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long addressId,
            @Valid @RequestBody UpdateAddressRequestDTO request) {

        log.info("PUT /api/address/{} called", addressId);

        if (!authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.failure("Invalid Authorization header", 401));
        }

        String token = authHeader.substring(7);

        AddressResponseDTO response =
                addressService.updateAddress(token, addressId, request);

        return ResponseEntity.ok(
                ApiResponse.success("Address updated successfully", response)
        );
    }


}
