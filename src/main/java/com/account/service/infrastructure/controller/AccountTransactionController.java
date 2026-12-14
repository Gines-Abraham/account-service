package com.account.service.infrastructure.controller;

import com.account.service.dto.AccountDocument;
import com.account.service.dto.DepositRequest;
import com.account.service.dto.WithdrawRequest;
import com.account.service.infrastructure.service.AccountTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/accounts/transactions")
public class AccountTransactionController {

    private final AccountTransactionService service;

    public AccountTransactionController(
            AccountTransactionService service) {

        this.service = service;
    }

    @PostMapping("/deposit")
    public Mono<ResponseEntity<AccountDocument>> deposit(
            @Valid @RequestBody DepositRequest request) {

        return service.deposit(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/withdraw")
    public Mono<ResponseEntity<AccountDocument>> withdraw(
            @Valid @RequestBody WithdrawRequest request) {

        return service.withdraw(request)
                .map(ResponseEntity::ok);
    }
}
