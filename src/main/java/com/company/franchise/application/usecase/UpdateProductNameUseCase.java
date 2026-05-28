package com.company.franchise.application.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.exception.BranchNotFoundException;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.exception.ProductNotFoundException;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class UpdateProductNameUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateProductNameUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public UpdateProductNameUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<ProductDTO> execute(String branchId, String productId, String name) {
        if (name == null || name.isBlank()) {
            log.warn("Validation failed: name is blank for product {}", productId);
            return Mono.error(new IllegalArgumentException("Product name must not be blank"));
        }
        log.debug("Updating product {} name to '{}' in branch {}", productId, name, branchId);

        return franchiseRepository.findFranchiseByBranchId(branchId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException("branch:" + branchId)))
                .flatMap(franchise -> {
                    var branch = franchise.findBranchById(branchId);
                    if (branch == null) {
                        return Mono.error(new BranchNotFoundException(branchId));
                    }
                    var product = branch.findProductById(productId);
                    if (product == null) {
                        return Mono.error(new ProductNotFoundException(productId));
                    }
                    product.updateName(name);
                    return franchiseRepository.save(franchise).thenReturn(product);
                })
                .doOnSuccess(product -> log.info("Product {} name updated to '{}' in branch {}", productId, name, branchId))
                .map(product -> new ProductDTO(product.getId(), product.getName(), product.getStock()));
    }
}
