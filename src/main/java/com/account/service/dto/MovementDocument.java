package com.account.service.dto;

import com.account.service.domain.MovementType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "movements")
@CompoundIndex(
        name = "operation_account_type_unique",
        def = "{'operationId': 1, 'accountId': 1, 'type': 1}",
        unique = true
)
public record MovementDocument(

        @Id
        String id,

        String operationId,

        String accountId,

        MovementType type,

        BigDecimal amount,

        BigDecimal fee,

        LocalDateTime operationDate

) {
}
