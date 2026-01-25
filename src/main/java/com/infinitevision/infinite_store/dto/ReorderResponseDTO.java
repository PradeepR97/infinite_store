package com.infinitevision.infinite_store.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class ReorderResponseDTO {


        private String orderId;
        private List<ReorderItem> products;


}
