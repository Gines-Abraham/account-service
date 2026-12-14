package com.account.service.feeStrategy;

import com.account.service.domain.AccountType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CurrentAccountFeeStrategy implements FeeStrategy {

    @Override
    public boolean supports(AccountType type) {
        return type == AccountType.CURRENT_ACCOUNT;
    }

    @Override
    public BigDecimal calculateFee(
            BigDecimal amount,
            int movementCount,
            int freeMovements,
            BigDecimal configuredFee) {

        if (movementCount < freeMovements) {
            return BigDecimal.ZERO;
        }

        return configuredFee;
    }
}
