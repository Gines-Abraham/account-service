package com.account.service.feeStrategy;

import com.account.service.util.BusinessException;
import com.account.service.domain.AccountType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FeeStrategySelector{

    private final List<FeeStrategy> strategies;

    public FeeStrategySelector(
            List<FeeStrategy> strategies) {

        this.strategies = strategies;
    }

    public FeeStrategy select(AccountType type) {

        return strategies.stream()
                .filter(strategy -> strategy.supports(type))
                .findFirst()
                .orElseThrow(() ->
                        new BusinessException(
                                "No existe estrategia para: " + type
                        )
                );
    }

}
