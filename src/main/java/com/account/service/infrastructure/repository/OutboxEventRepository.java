package com.account.service.infrastructure.repository;

import com.account.service.dto.OutboxEventDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface OutboxEventRepository extends ReactiveMongoRepository<OutboxEventDocument, String> {

    Flux<OutboxEventDocument> findByStatus(String status);
}
