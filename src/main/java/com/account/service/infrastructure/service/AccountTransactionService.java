package com.account.service.infrastructure.service;

import com.account.service.domain.MovementType;
import com.account.service.dto.*;
import com.account.service.infrastructure.repository.AccountBalanceOperations;
import com.account.service.infrastructure.repository.MovementRepository;
import com.account.service.infrastructure.repository.OutboxEventRepository;
import com.account.service.util.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AccountTransactionService {

    private final AccountBalanceOperations balanceOperations;
    private final MovementRepository movementRepository;
    private final OutboxEventRepository outboxRepository;
    private final TransactionalOperator transactionalOperator;
    private final ObjectMapper objectMapper;

    public AccountTransactionService(
            AccountBalanceOperations balanceOperations,
            MovementRepository movementRepository,
            OutboxEventRepository outboxRepository,
            TransactionalOperator transactionalOperator,
            ObjectMapper objectMapper) {

        this.balanceOperations = balanceOperations;
        this.movementRepository = movementRepository;
        this.outboxRepository = outboxRepository;
        this.transactionalOperator = transactionalOperator;
        this.objectMapper = objectMapper;
    }

    public Mono<AccountDocument> deposit(
            DepositRequest request) {

        return Mono.defer(() -> {

            validateAmount(request.amount());

            return balanceOperations.credit(
                            request.accountId(),
                            request.amount()
                    )
                    .switchIfEmpty(
                            Mono.error(
                                    new BusinessException(
                                            "Cuenta no encontrada"
                                    )
                            )
                    )
                    .flatMap(account ->
                            registerMovement(
                                    request.operationId(),
                                    request.accountId(),
                                    MovementType.DEPOSIT,
                                    request.amount(),
                                    BigDecimal.ZERO
                            ).thenReturn(account)
                    )
                    .as(transactionalOperator::transactional);
        });
    }

    public Mono<AccountDocument> withdraw(
            WithdrawRequest request) {

        return Mono.defer(() -> {

            validateAmount(request.amount());

            return balanceOperations.debit(
                            request.accountId(),
                            request.amount()
                    )
                    .switchIfEmpty(
                            Mono.error(
                                    new BusinessException(
                                            "Saldo insuficiente o cuenta inexistente"
                                    )
                            )
                    )
                    .flatMap(account ->
                            registerMovement(
                                    request.operationId(),
                                    request.accountId(),
                                    MovementType.WITHDRAW,
                                    request.amount(),
                                    BigDecimal.ZERO
                            ).thenReturn(account)
                    )
                    .as(transactionalOperator::transactional);
        });
    }

    private Mono<Void> registerMovement(
            String operationId,
            String accountId,
            MovementType type,
            BigDecimal amount,
            BigDecimal fee) {

        MovementDocument movement =
                new MovementDocument(
                        null,
                        operationId,
                        accountId,
                        type,
                        amount,
                        fee,
                        LocalDateTime.now()
                );

        return movementRepository.save(movement)
                .flatMap(saved -> {

                    String payload;

                    try {
                        payload = objectMapper.writeValueAsString(saved);
                    } catch (Exception exception) {
                        return Mono.error(exception);
                    }

                    OutboxEventDocument event =
                            new OutboxEventDocument(
                                    UUID.randomUUID().toString(),
                                    accountId,
                                    "ACCOUNT_MOVEMENT_CREATED",
                                    payload,
                                    "PENDING",
                                    LocalDateTime.now()
                            );

                    return outboxRepository.save(event);
                })
                .then();
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "El monto debe ser mayor que cero"
            );
        }
    }
}
