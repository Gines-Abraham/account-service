package com.account.service.infrastructure.service;

import com.account.service.domain.AccountType;
import com.account.service.dto.AccountDocument;
import com.account.service.infrastructure.repository.AccountRepository;
import com.account.service.util.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository repository;

    @InjectMocks
    private AccountService service;

    @Test
    void createsAccountWithDefaultValuesWhenCustomerHasNoAccounts() {
        when(repository.findByCustomerId("customer-1")).thenReturn(Flux.empty());
        when(repository.save(any(AccountDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        AccountDocument result = service.createAccount(
                "customer-1",
                AccountType.SAVINGS
        ).block();

        assertNotNull(result);
        assertEquals("customer-1", result.customerId());
        assertNotNull(result.accountNumber());
        assertEquals(AccountType.SAVINGS, result.accountType());
        assertEquals(BigDecimal.ZERO, result.balance());
        assertEquals(5, result.freeMovements());
        assertEquals(new BigDecimal("2.00"), result.movementCost());
        verify(repository).save(any(AccountDocument.class));
    }

    @Test
    void rejectsSecondSavingsAccount() {
        AccountDocument existing = account(AccountType.SAVINGS);
        when(repository.findByCustomerId("customer-1")).thenReturn(Flux.just(existing));

        assertThrows(BusinessException.class, () ->
                service.createAccount("customer-1", AccountType.SAVINGS).block()
        );

        verify(repository, never()).save(any(AccountDocument.class));
    }

    @Test
    void rejectsSecondCurrentAccount() {
        AccountDocument existing = account(AccountType.CURRENT_ACCOUNT);
        when(repository.findByCustomerId("customer-1")).thenReturn(Flux.just(existing));

        assertThrows(BusinessException.class, () ->
                service.createAccount("customer-1", AccountType.CURRENT_ACCOUNT).block()
        );

        verify(repository, never()).save(any(AccountDocument.class));
    }

    private AccountDocument account(AccountType type) {
        return new AccountDocument(
                "account-1",
                "customer-1",
                "number-1",
                type,
                BigDecimal.ZERO,
                5,
                new BigDecimal("2.00"),
                null
        );
    }
}
