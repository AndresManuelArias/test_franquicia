package com.company.franchise.application.usecase;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.application.dto.BranchDTO;
import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class AddBranchUseCase {

    private static final Logger log = LoggerFactory.getLogger(AddBranchUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public AddBranchUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<BranchDTO> execute(String franchiseId, String name) {
        if (name == null || name.isBlank()) {
            log.warn("Validation failed: branch name is blank for franchise {}", franchiseId);
            return Mono.error(new IllegalArgumentException("Branch name must not be blank"));
        }
        log.debug("Adding branch '{}' to franchise {}", name, franchiseId);

        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)))
                .flatMap(franchise -> {
                    var branch = Branch.create(name);
                    franchise.addBranch(branch);
                    return franchiseRepository.save(franchise)
                            .thenReturn(branch);
                })
                .doOnSuccess(branch -> log.info("Branch '{}' added to franchise {} with id: {}",
                        name, franchiseId, branch.getId()))
                .map(this::toBranchDTO);
    }

    private BranchDTO toBranchDTO(Branch branch) {
        var products = branch.getProducts().stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getStock()))
                .toList();
        return new BranchDTO(branch.getId(), branch.getName(), products);
    }
}
