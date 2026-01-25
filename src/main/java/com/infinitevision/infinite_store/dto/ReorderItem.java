package com.infinitevision.infinite_store.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ReorderItem {
    private Long productId;
    private String productName;
    private double price;
    private int quantity;
}

