package com.company.franchise.application.usecase;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.exception.BranchNotFoundException;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.model.Product;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class AddProductUseCase {

    private static final Logger log = LoggerFactory.getLogger(AddProductUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public AddProductUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<ProductDTO> execute(String branchId, String name, int stock) {
        if (name == null || name.isBlank()) {
            log.warn("Validation failed: product name is blank for branch {}", branchId);
            return Mono.error(new IllegalArgumentException("Product name must not be blank"));
        }
        if (stock < 0) {
            log.warn("Validation failed: negative stock for branch {}", branchId);
            return Mono.error(new IllegalArgumentException("Product stock must not be negative"));
        }
        log.debug("Adding product '{}' (stock: {}) to branch {}", name, stock, branchId);

        return franchiseRepository.findFranchiseByBranchId(branchId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException("branch:" + branchId)))
                .flatMap(franchise -> {
                    var branch = franchise.findBranchById(branchId);
                    if (branch == null) {
                        return Mono.error(new BranchNotFoundException(branchId));
                    }
                    var product = new Product(UUID.randomUUID().toString(), name, stock);
                    branch.addProduct(product);
                    return franchiseRepository.save(franchise).thenReturn(product);
                })
                .doOnSuccess(product -> log.info("Product '{}' added to branch {} with id: {}",
                        name, branchId, product.getId()))
                .map(product -> new ProductDTO(product.getId(), product.getName(), product.getStock()));
    }
}
