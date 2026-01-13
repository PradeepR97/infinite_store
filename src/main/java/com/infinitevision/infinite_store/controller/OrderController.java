package com.infinitevision.infinite_store.controller;

import com.infinitevision.infinite_store.dto.ApiResponse;
import com.infinitevision.infinite_store.dto.OrderResponse;
import com.infinitevision.infinite_store.dto.PlaceOrderRequest;
import com.infinitevision.infinite_store.dto.ReorderResponseDTO;
import com.infinitevision.infinite_store.security.JwtService;
import com.infinitevision.infinite_store.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final JwtService jwtService;
    // ✅ PLACE ORDER
    @PostMapping("/place")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestBody PlaceOrderRequest request
    ) {

        log.info("Received request to place order");

        try {
            OrderResponse response = orderService.placeOrder(authorizationHeader, request);
            log.info("Order placed successfully, orderId={}", response.getOrderId());

            return ResponseEntity.ok(
                    ApiResponse.success("Order placed successfully", response)
            );

        } catch (Exception e) {
            log.error("Failed to place order: {}", e.getMessage(), e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to place order: " + e.getMessage(), 500));
        }
    }

    // ✅ GET ALL ORDERS (ORDER HISTORY)
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders(
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        log.info("Received request to fetch all orders");

        try {
            List<OrderResponse> orders = orderService.getAllOrders(authorizationHeader);

            log.info("Fetched {} orders successfully", orders.size());

            return ResponseEntity.ok(
                    ApiResponse.success("Orders fetched successfully", orders)
            );

        } catch (Exception e) {
            log.error("Failed to fetch orders: {}", e.getMessage(), e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to fetch orders: " + e.getMessage(), 500));
        }
    }
    @GetMapping("/{orderId}")
    public ResponseEntity<ReorderResponseDTO> reorder(
            @PathVariable String orderId,
            @RequestHeader("Authorization") String authorizationHeader) {

        log.info("Reorder API called with orderId: {}", orderId);

        // Extract token
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Authorization token missing or invalid");
        }

        String token = authorizationHeader.substring(7);

        // Extract userId from token
        Long userId = jwtService.extractUserId(token);

        if (userId == null) {
            throw new RuntimeException("Invalid token");
        }

        ReorderResponseDTO response =
                orderService.getReorderDetails(orderId, userId);

        log.info("Reorder API success for orderId: {}", orderId);

        return ResponseEntity.ok(response);
    }





}