package com.account.service.feeStrategy;

import com.account.service.domain.AccountType;

import java.math.BigDecimal;

public interface FeeStrategy {

    boolean supports(AccountType type);

    BigDecimal calculateFee(
            BigDecimal amount,
            int movementCount,
            int freeMovements,
            BigDecimal configuredFee
    );

}
