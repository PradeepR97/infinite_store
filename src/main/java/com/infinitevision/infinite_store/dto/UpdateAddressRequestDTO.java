package com.infinitevision.infinite_store.dto;

import com.infinitevision.infinite_store.domain.model.enums.AddressType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAddressRequestDTO {

    @NotBlank
    private String addressLine1;

    private String addressLine2;

    private String landmark;

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @NotBlank
    private String pincode;

    @NotNull
    private AddressType addressType;

    private Boolean defaultAddress; // optional (true/false)
}

