package com.account.service.infrastructure.repository;

import com.account.service.dto.AccountDocument;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

@Repository
public interface AccountRepository extends ReactiveMongoRepository<AccountDocument,String> {

    Flux<AccountDocument> findByCustomerId(String customerId);

}
