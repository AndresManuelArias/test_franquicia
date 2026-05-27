package com.company.franchise.application.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.domain.exception.BranchNotFoundException;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class DeleteProductUseCase {

    private static final Logger log = LoggerFactory.getLogger(DeleteProductUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public DeleteProductUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<Void> execute(String branchId, String productId) {
        log.debug("Deleting product {} from branch {}", productId, branchId);

        return franchiseRepository.findFranchiseByBranchId(branchId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException("branch:" + branchId)))
                .flatMap(franchise -> {
                    var branch = franchise.findBranchById(branchId);
                    if (branch == null) {
                        return Mono.error(new BranchNotFoundException(branchId));
                    }
                    branch.removeProduct(productId);
                    return franchiseRepository.save(franchise).then();
                })
                .doOnSuccess(v -> log.info("Product {} deleted from branch {}", productId, branchId));
    }
}
