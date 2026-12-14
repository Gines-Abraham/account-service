package com.account.service.infrastructure.service;

import com.account.service.domain.MovementType;
import com.account.service.dto.AccountDocument;
import com.account.service.dto.DepositRequest;
import com.account.service.dto.MovementDocument;
import com.account.service.dto.OutboxEventDocument;
import com.account.service.dto.WithdrawRequest;
import com.account.service.infrastructure.repository.AccountBalanceOperations;
import com.account.service.infrastructure.repository.MovementRepository;
import com.account.service.infrastructure.repository.OutboxEventRepository;
import com.account.service.util.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountTransactionServiceTest {

    @Mock
    private AccountBalanceOperations balanceOperations;

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private OutboxEventRepository outboxRepository;

    @Mock
    private TransactionalOperator transactionalOperator;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AccountTransactionService service;

    @BeforeEach
    void passThroughTransactions() {
        org.mockito.Mockito.lenient()
                .when(transactionalOperator.transactional(org.mockito.ArgumentMatchers.<Mono<AccountDocument>>any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void depositsAndPersistsMovementAndOutboxEvent() throws Exception {
        AccountDocument account = account();
        MovementDocument movement = new MovementDocument(
                null,
                "operation-1",
                "account-1",
                MovementType.DEPOSIT,
                new BigDecimal("12.50"),
                BigDecimal.ZERO,
                null
        );
        when(balanceOperations.credit("account-1", new BigDecimal("12.50")))
                .thenReturn(Mono.just(account));
        when(movementRepository.save(any(MovementDocument.class))).thenReturn(Mono.just(movement));
        when(objectMapper.writeValueAsString(movement)).thenReturn("{\"type\":\"DEPOSIT\"}");
        when(outboxRepository.save(any(OutboxEventDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        AccountDocument result = service.deposit(new DepositRequest(
                "operation-1",
                "account-1",
                new BigDecimal("12.50")
        )).block();

        assertSame(account, result);
        ArgumentCaptor<MovementDocument> movementCaptor =
                ArgumentCaptor.forClass(MovementDocument.class);
        verify(movementRepository).save(movementCaptor.capture());
        assertEquals(MovementType.DEPOSIT, movementCaptor.getValue().type());
        assertEquals(new BigDecimal("12.50"), movementCaptor.getValue().amount());
        ArgumentCaptor<OutboxEventDocument> outboxCaptor =
                ArgumentCaptor.forClass(OutboxEventDocument.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        assertEquals("ACCOUNT_MOVEMENT_CREATED", outboxCaptor.getValue().eventType());
        assertEquals("{\"type\":\"DEPOSIT\"}", outboxCaptor.getValue().payload());
        assertEquals("PENDING", outboxCaptor.getValue().status());
    }

    @Test
    void withdrawsAndRecordsWithdrawMovement() throws Exception {
        AccountDocument account = account();
        MovementDocument movement = new MovementDocument(
                null,
                "operation-2",
                "account-1",
                MovementType.WITHDRAW,
                new BigDecimal("4.00"),
                BigDecimal.ZERO,
                null
        );
        when(balanceOperations.debit("account-1", new BigDecimal("4.00")))
                .thenReturn(Mono.just(account));
        when(movementRepository.save(any(MovementDocument.class))).thenReturn(Mono.just(movement));
        when(objectMapper.writeValueAsString(movement)).thenReturn("{\"type\":\"WITHDRAW\"}");
        when(outboxRepository.save(any(OutboxEventDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        AccountDocument result = service.withdraw(new WithdrawRequest(
                "operation-2",
                "account-1",
                new BigDecimal("4.00")
        )).block();

        assertSame(account, result);
        ArgumentCaptor<MovementDocument> captor =
                ArgumentCaptor.forClass(MovementDocument.class);
        verify(movementRepository).save(captor.capture());
        assertEquals(MovementType.WITHDRAW, captor.getValue().type());
        verify(outboxRepository).save(any(OutboxEventDocument.class));
    }

    @Test
    void rejectsNonPositiveDepositBeforeChangingBalance() {
        assertThrows(BusinessException.class, () ->
                service.deposit(new DepositRequest(
                        "operation-1",
                        "account-1",
                        BigDecimal.ZERO
                )).block()
        );

        verify(balanceOperations, org.mockito.Mockito.never())
                .credit(any(), any());
    }

    @Test
    void failsWhenAccountCannotBeCredited() {
        when(balanceOperations.credit("account-1", BigDecimal.ONE)).thenReturn(Mono.empty());

        assertThrows(BusinessException.class, () ->
                service.deposit(new DepositRequest("operation-1", "account-1", BigDecimal.ONE))
                        .block()
        );
    }

    @Test
    void failsWhenWithdrawalCannotBeDebited() {
        when(balanceOperations.debit("account-1", BigDecimal.ONE)).thenReturn(Mono.empty());

        assertThrows(BusinessException.class, () ->
                service.withdraw(new WithdrawRequest("operation-1", "account-1", BigDecimal.ONE))
                        .block()
        );
    }

    private AccountDocument account() {
        return new AccountDocument(
                "account-1",
                "customer-1",
                "number-1",
                com.account.service.domain.AccountType.SAVINGS,
                new BigDecimal("20.00"),
                5,
                new BigDecimal("2.00"),
                null
        );
    }
}
