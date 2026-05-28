package com.company.franchise.infrastructure.persistence.mongodb;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Mono;

@Repository
public interface ReactiveMongoFranchiseRepository extends ReactiveMongoRepository<FranchiseDocument, String> {

    @Query("{'branches.id': ?0}")
    Mono<FranchiseDocument> findByBranchId(String branchId);
}
