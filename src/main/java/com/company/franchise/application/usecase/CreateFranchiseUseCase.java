package com.company.franchise.application.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import com.company.franchise.application.dto.BranchDTO;
import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class CreateFranchiseUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateFranchiseUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public CreateFranchiseUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<FranchiseDTO> execute(String name) {
        if (name == null || name.isBlank()) {
            log.warn("Validation failed: name is blank");
            return Mono.error(new IllegalArgumentException("Franchise name must not be blank"));
        }
        log.debug("Creating franchise with name: {}", name);
        return Mono.fromCallable(() -> Franchise.create(name))
                .flatMap(franchiseRepository::save)
                .doOnSuccess(franchise -> log.info("Franchise persisted with id: {}", franchise.getId()))
                .map(franchise -> new FranchiseDTO(franchise.getId(), franchise.getName(),
                        franchise.getCreatedAt(), toBranchDTOs(franchise)));
    }

    private List<BranchDTO> toBranchDTOs(Franchise franchise) {
        return franchise.getBranches().stream()
                .map(this::toBranchDTO)
                .toList();
    }

    private BranchDTO toBranchDTO(Branch branch) {
        var products = branch.getProducts().stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getStock()))
                .toList();
        return new BranchDTO(branch.getId(), branch.getName(), products);
    }
}
