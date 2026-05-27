package com.company.franchise.infrastructure.persistence.mongodb;

import java.util.Collections;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.model.Product;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private static final Logger log = LoggerFactory.getLogger(FranchiseRepositoryAdapter.class);

    private final ReactiveMongoFranchiseRepository reactiveRepository;

    public FranchiseRepositoryAdapter(ReactiveMongoFranchiseRepository reactiveRepository) {
        this.reactiveRepository = reactiveRepository;
    }

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        log.debug("Saving franchise: id={}, name={}", franchise.getId(), franchise.getName());
        var document = toDocument(franchise);
        return reactiveRepository.save(document)
                .doOnSuccess(saved -> log.debug("Franchise saved: id={}", saved.getId()))
                .map(this::toDomain);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        log.debug("Finding franchise by id: {}", id);
        return reactiveRepository.findById(id)
                .doOnNext(found -> log.debug("Franchise found: id={}", found.getId()))
                .doOnSuccess(v -> log.debug("Franchise lookup completed for id={}", id))
                .map(this::toDomain);
    }

    @Override
    public Mono<Franchise> findFranchiseByBranchId(String branchId) {
        log.debug("Finding franchise by branch id: {}", branchId);
        return reactiveRepository.findByBranchId(branchId)
                .doOnNext(found -> log.debug("Franchise {} found for branch {}", found.getId(), branchId))
                .map(this::toDomain);
    }

    @Override
    public Flux<Franchise> findAll() {
        return reactiveRepository.findAll()
                .map(this::toDomain);
    }

    @Override
    public Flux<Franchise> findAll(int page, int size) {
        log.debug("Finding franchises with pagination — page: {}, size: {}", page, size);
        return reactiveRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .skip((long) page * size)
                .take(size)
                .map(this::toDomain);
    }

    @Override
    public Mono<Long> count() {
        return reactiveRepository.count()
                .doOnNext(total -> log.debug("Total franchises: {}", total));
    }

    private FranchiseDocument toDocument(Franchise franchise) {
        var branchDocs = Optional.ofNullable(franchise.getBranches())
                .orElse(Collections.emptyList())
                .stream()
                .map(b -> new BranchDocument(b.getId(), b.getName(),
                        Optional.ofNullable(b.getProducts())
                                .orElse(Collections.emptyList())
                                .stream()
                                .map(p -> new ProductDocument(p.getId(), p.getName(), p.getStock()))
                                .toList()))
                .toList();
        return new FranchiseDocument(franchise.getId(), franchise.getName(), franchise.getCreatedAt(), branchDocs);
    }

    private Franchise toDomain(FranchiseDocument document) {
        var branches = Optional.ofNullable(document.getBranches())
                .orElse(Collections.emptyList())
                .stream()
                .map(b -> Branch.builder()
                        .id(b.getId())
                        .name(b.getName())
                        .products(Optional.ofNullable(b.getProducts())
                                .orElse(Collections.emptyList())
                                .stream()
                                .map(p -> Product.builder()
                                        .id(p.getId())
                                        .name(p.getName())
                                        .stock(p.getStock())
                                        .build())
                                .toList())
                        .build())
                .toList();
        return Franchise.builder()
                .id(document.getId())
                .name(document.getName())
                .createdAt(document.getCreatedAt())
                .branches(branches)
                .build();
    }
}
