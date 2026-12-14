package com.account.service.infrastructure.controller;

import com.account.service.domain.AccountType;
import com.account.service.dto.AccountDocument;
import com.account.service.dto.MovementDocument;
import com.account.service.infrastructure.repository.AccountRepository;
import com.account.service.infrastructure.repository.MovementRepository;
import com.account.service.infrastructure.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AccountRepository accountRepository;
    private final MovementRepository movementRepository;

    public AccountController(
            AccountService accountService,
            AccountRepository accountRepository,
            MovementRepository movementRepository) {

        this.accountService = accountService;
        this.accountRepository = accountRepository;
        this.movementRepository = movementRepository;
    }

    @PostMapping
    public Mono<ResponseEntity<AccountDocument>> create(
            @RequestParam String customerId,
            @RequestParam AccountType type) {

        return accountService.createAccount(customerId, type)
                .map(account ->
                        ResponseEntity.status(HttpStatus.CREATED)
                                .body(account)
                );
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<AccountDocument>> findById(
            @PathVariable String id) {

        return accountRepository.findById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public Flux<AccountDocument> findByCustomer(
            @PathVariable String customerId) {

        return accountRepository.findByCustomerId(customerId);
    }

    @GetMapping("/{id}/movements")
    public Flux<MovementDocument> movements(
            @PathVariable String id) {

        return movementRepository
                .findByAccountIdOrderByOperationDateDesc(id);
    }

    @GetMapping("/{id}/movements/latest")
    public Flux<MovementDocument> latestMovements(
            @PathVariable String id) {

        return movementRepository
                .findTop10ByAccountIdOrderByOperationDateDesc(id);
    }
}
