package com.account.service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record WithdrawRequest(

        @NotBlank
        String operationId,

        @NotBlank
        String accountId,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount

) {
}
