package com.company.franchise.application.usecase;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.application.dto.BranchDTO;
import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.exception.BranchNotFoundException;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class UpdateBranchNameUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateBranchNameUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public UpdateBranchNameUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<BranchDTO> execute(String franchiseId, String branchId, String name) {
        if (name == null || name.isBlank()) {
            log.warn("Validation failed: name is blank for branch {}", branchId);
            return Mono.error(new IllegalArgumentException("Branch name must not be blank"));
        }
        log.debug("Updating branch {} name to '{}' in franchise {}", branchId, name, franchiseId);

        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)))
                .flatMap(franchise -> {
                    var branch = franchise.findBranchById(branchId);
                    if (branch == null) {
                        return Mono.error(new BranchNotFoundException(branchId));
                    }
                    branch.updateName(name);
                    return franchiseRepository.save(franchise).thenReturn(branch);
                })
                .doOnSuccess(branch -> log.info("Branch {} name updated to '{}' in franchise {}", branchId, name, franchiseId))
                .map(this::toBranchDTO);
    }

    private BranchDTO toBranchDTO(Branch branch) {
        var products = branch.getProducts().stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getStock()))
                .toList();
        return new BranchDTO(branch.getId(), branch.getName(), products);
    }
}
