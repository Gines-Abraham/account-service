package com.account.service.feeStrategy;

import com.account.service.domain.AccountType;
import com.account.service.util.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeeStrategyTest {

    private final CurrentAccountFeeStrategy currentAccountStrategy =
            new CurrentAccountFeeStrategy();
    private final SavingsFeeStrategy savingsStrategy = new SavingsFeeStrategy();

    @Test
    void strategiesSupportOnlyTheirAccountType() {
        assertTrue(currentAccountStrategy.supports(AccountType.CURRENT_ACCOUNT));
        assertFalse(currentAccountStrategy.supports(AccountType.SAVINGS));
        assertTrue(savingsStrategy.supports(AccountType.SAVINGS));
        assertFalse(savingsStrategy.supports(AccountType.CURRENT_ACCOUNT));
    }

    @Test
    void returnsNoFeeUntilFreeMovementLimitIsReached() {
        BigDecimal configuredFee = new BigDecimal("2.00");

        assertEquals(BigDecimal.ZERO, currentAccountStrategy.calculateFee(
                BigDecimal.TEN, 4, 5, configuredFee
        ));
        assertEquals(configuredFee, currentAccountStrategy.calculateFee(
                BigDecimal.TEN, 5, 5, configuredFee
        ));
        assertEquals(BigDecimal.ZERO, savingsStrategy.calculateFee(
                BigDecimal.TEN, 0, 1, configuredFee
        ));
        assertEquals(configuredFee, savingsStrategy.calculateFee(
                BigDecimal.TEN, 1, 1, configuredFee
        ));
    }

    @Test
    void selectorReturnsMatchingStrategy() {
        FeeStrategySelector selector = new FeeStrategySelector(
                List.of(currentAccountStrategy, savingsStrategy)
        );

        assertSame(currentAccountStrategy, selector.select(AccountType.CURRENT_ACCOUNT));
        assertSame(savingsStrategy, selector.select(AccountType.SAVINGS));
    }

    @Test
    void selectorFailsWhenNoStrategySupportsType() {
        FeeStrategySelector selector = new FeeStrategySelector(
                List.of(currentAccountStrategy, savingsStrategy)
        );

        assertThrows(BusinessException.class, () -> selector.select(AccountType.FIXED_TERM));
    }
}
