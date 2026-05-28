package com.company.franchise.application.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import com.company.franchise.application.dto.BranchDTO;
import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class UpdateFranchiseNameUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateFranchiseNameUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public UpdateFranchiseNameUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<FranchiseDTO> execute(String id, String name) {
        if (name == null || name.isBlank()) {
            log.warn("Validation failed: name is blank for franchise {}", id);
            return Mono.error(new IllegalArgumentException("Franchise name must not be blank"));
        }
        log.debug("Updating franchise {} name to '{}'", id, name);
        return franchiseRepository.findById(id)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(id)))
                .doOnNext(franchise -> log.debug("Franchise {} found, updating name", id))
                .flatMap(franchise -> {
                    franchise.updateName(name);
                    return franchiseRepository.save(franchise);
                })
                .doOnSuccess(franchise -> log.info("Franchise {} name updated to '{}'", id, name))
                .map(UpdateFranchiseNameUseCase::toDTO);
    }

    private static FranchiseDTO toDTO(Franchise franchise) {
        var branches = franchise.getBranches().stream()
                .map(UpdateFranchiseNameUseCase::toBranchDTO)
                .toList();
        return new FranchiseDTO(franchise.getId(), franchise.getName(), franchise.getCreatedAt(), branches);
    }

    private static BranchDTO toBranchDTO(Branch branch) {
        var products = branch.getProducts().stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getStock()))
                .toList();
        return new BranchDTO(branch.getId(), branch.getName(), products);
    }
}
