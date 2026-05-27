package com.company.franchise.application.usecase;

import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class CreateFranchiseUseCase {

    private final FranchiseRepository franchiseRepository;

    public CreateFranchiseUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<FranchiseDTO> execute(String name) {
        if (name == null || name.isBlank()) {
            return Mono.error(new IllegalArgumentException("Franchise name must not be blank"));
        }
        return Mono.fromCallable(() -> Franchise.create(name))
                .flatMap(franchiseRepository::save)
                .map(franchise -> new FranchiseDTO(franchise.getId(), franchise.getName(), franchise.getCreatedAt()));
    }
}
