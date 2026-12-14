package com.account.service.infrastructure.repository;


import com.account.service.dto.AccountDocument;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Repository
public class AccountBalanceOperations {

    private final ReactiveMongoTemplate mongoTemplate;

    public AccountBalanceOperations(
            ReactiveMongoTemplate mongoTemplate) {

        this.mongoTemplate = mongoTemplate;
    }

    public Mono<AccountDocument> debit(
            String accountId,
            BigDecimal amount) {

        Query query = new Query(
                Criteria.where("_id").is(accountId)
                        .and("balance").gte(amount)
        );

        Update update = new Update()
                .inc("balance", amount.negate());

        return mongoTemplate.findAndModify(
                query,
                update,
                org.springframework.data.mongodb.core
                        .FindAndModifyOptions.options()
                        .returnNew(true),
                AccountDocument.class
        );
    }

    public Mono<AccountDocument> credit(
            String accountId,
            BigDecimal amount) {

        Query query = new Query(
                Criteria.where("_id").is(accountId)
        );

        Update update = new Update()
                .inc("balance", amount);

        return mongoTemplate.findAndModify(
                query,
                update,
                org.springframework.data.mongodb.core
                        .FindAndModifyOptions.options()
                        .returnNew(true),
                AccountDocument.class
        );
    }
}
