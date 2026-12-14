package com.account.service.dto;

import com.account.service.domain.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Movement(

        String id,
        String accountId,
        MovementType type,
        BigDecimal amount,
        LocalDateTime operationDate

) {
}
