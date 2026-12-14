package com.account.service.dto;

import com.account.service.domain.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountMovementEvent(

        String eventId,
        String operationId,
        String accountId,
        MovementType movementType,
        BigDecimal amount,
        BigDecimal fee,
        LocalDateTime occurredAt

) {
}
