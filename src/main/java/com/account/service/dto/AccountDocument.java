package com.account.service.dto;

import com.account.service.domain.AccountType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "accounts")
public record AccountDocument(

        @Id
        String id,
        String customerId,
        String accountNumber,
        AccountType accountType,
        BigDecimal balance,
        Integer freeMovements,
        BigDecimal movementCost,
        Long version
) {
}
