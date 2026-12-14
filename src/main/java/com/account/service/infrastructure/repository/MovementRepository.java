package com.account.service.infrastructure.repository;

import com.account.service.dto.MovementDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface MovementRepository extends ReactiveMongoRepository<MovementDocument, String> {

    Flux<MovementDocument> findByAccountIdOrderByOperationDateDesc(
            String accountId
    );

    Flux<MovementDocument> findTop10ByAccountIdOrderByOperationDateDesc(
            String accountId
    );
}
