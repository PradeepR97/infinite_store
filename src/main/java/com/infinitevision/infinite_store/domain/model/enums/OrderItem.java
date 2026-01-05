package com.infinitevision.infinite_store.domain.model.enums;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderId;

    private Long productId;
    private String productName;

    private Integer quantity;
    private Double price;
    private Double totalPrice;
}
