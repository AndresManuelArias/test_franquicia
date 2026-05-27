package com.company.franchise.infrastructure.persistence.mongodb;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private final ReactiveMongoFranchiseRepository reactiveRepository;

    public FranchiseRepositoryAdapter(ReactiveMongoFranchiseRepository reactiveRepository) {
        this.reactiveRepository = reactiveRepository;
    }

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        var document = toDocument(franchise);
        return reactiveRepository.save(document).map(this::toDomain);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return reactiveRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Flux<Franchise> findAll() {
        return reactiveRepository.findAll().map(this::toDomain);
    }

    @Override
    public Flux<Franchise> findAll(int page, int size) {
        return reactiveRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .skip((long) page * size)
                .take(size)
                .map(this::toDomain);
    }

    @Override
    public Mono<Long> count() {
        return reactiveRepository.count();
    }

    private FranchiseDocument toDocument(Franchise franchise) {
        return new FranchiseDocument(franchise.getId(), franchise.getName(), franchise.getCreatedAt());
    }

    private Franchise toDomain(FranchiseDocument document) {
        return Franchise.builder()
                .id(document.getId())
                .name(document.getName())
                .createdAt(document.getCreatedAt())
                .build();
    }
}
