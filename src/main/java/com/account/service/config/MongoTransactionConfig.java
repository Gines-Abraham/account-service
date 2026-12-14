package com.account.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.ReactiveMongoTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;

public class MongoTransactionConfig {

    @Bean
    public ReactiveMongoTransactionManager transactionManager(
            ReactiveMongoDatabaseFactory databaseFactory) {

        return new ReactiveMongoTransactionManager(
                databaseFactory
        );
    }

    @Bean
    public TransactionalOperator transactionalOperator(
            ReactiveMongoTransactionManager transactionManager) {

        return TransactionalOperator.create(
                transactionManager
        );
    }

}
