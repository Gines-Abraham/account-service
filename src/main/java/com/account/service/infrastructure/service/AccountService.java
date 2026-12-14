package com.account.service.infrastructure.service;

import com.account.service.util.BusinessException;
import com.account.service.dto.AccountDocument;
import com.account.service.domain.AccountType;
import com.account.service.infrastructure.repository.AccountRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    public Mono<AccountDocument> createAccount(
            String customerId,
            AccountType accountType) {

        return repository.findByCustomerId(customerId)
                .collectList()
                .flatMap(accounts -> {

                    validateAccountType(
                            accounts,
                            accountType
                    );

                    AccountDocument account =
                            new AccountDocument(
                                    null,
                                    customerId,
                                    UUID.randomUUID().toString(),
                                    accountType,
                                    BigDecimal.ZERO,
                                    5,
                                    new BigDecimal("2.00"),
                                    null
                            );

                    return repository.save(account);
                });
    }

    private void validateAccountType(
            List<AccountDocument> accounts,
            AccountType type) {

        long count = accounts.stream()
                .filter(account ->
                        account.accountType() == type)
                .count();

        if (type == AccountType.SAVINGS && count >= 1) {
            throw new BusinessException(
                    "El cliente ya tiene una cuenta de ahorro"
            );
        }

        if (type == AccountType.CURRENT_ACCOUNT && count >= 1) {
            throw new BusinessException(
                    "El cliente ya tiene una cuenta corriente"
            );
        }
    }

}
