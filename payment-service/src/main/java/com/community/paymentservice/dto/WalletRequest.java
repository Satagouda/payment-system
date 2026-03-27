package com.community.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WalletRequest {

    @NotBlank
    private String userName;
}