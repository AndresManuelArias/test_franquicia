package com.company.franchise.application.usecase;

import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class UpdateFranchiseNameUseCase {

    private final FranchiseRepository franchiseRepository;

    public UpdateFranchiseNameUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<FranchiseDTO> execute(String id, String name) {
        if (name == null || name.isBlank()) {
            return Mono.error(new IllegalArgumentException("Franchise name must not be blank"));
        }
        return franchiseRepository.findById(id)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(id)))
                .flatMap(franchise -> {
                    franchise.updateName(name);
                    return franchiseRepository.save(franchise);
                })
                .map(franchise -> new FranchiseDTO(franchise.getId(), franchise.getName(), franchise.getCreatedAt()));
    }
}
