package com.company.franchise.infrastructure.persistence.mongodb;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReactiveMongoFranchiseRepository extends ReactiveMongoRepository<FranchiseDocument, String> {
}
