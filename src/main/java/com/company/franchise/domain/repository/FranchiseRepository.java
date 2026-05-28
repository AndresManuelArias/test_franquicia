package com.company.franchise.domain.repository;

import com.company.franchise.domain.model.Franchise;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FranchiseRepository {
    Mono<Franchise> save(Franchise franchise);
    Mono<Franchise> findById(String id);
    Mono<Franchise> findFranchiseByBranchId(String branchId);
    Flux<Franchise> findAll();
    Flux<Franchise> findAll(int page, int size);
    Mono<Long> count();
}
