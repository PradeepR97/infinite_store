package com.infinitevision.infinite_store.domain.model.enums;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", unique = true)
    private String orderId;

    private Long userId;
    private Long addressId;


    private Double itemTotal;
    private Double deliveryFee;
    private Double discount;
    private Double grandTotal;


    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    private Integer arrivalTimeInSeconds;
    private String deliveryStatusText;
    private Boolean onTime;


    @Enumerated(EnumType.STRING)
    private Payment paymentMethod;
    private String paymentStatus;
    private String paymentMessage;

    private LocalDateTime createdAt;
}
