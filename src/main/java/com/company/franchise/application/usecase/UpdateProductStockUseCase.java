package com.company.franchise.application.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.exception.BranchNotFoundException;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.exception.ProductNotFoundException;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class UpdateProductStockUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateProductStockUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public UpdateProductStockUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<ProductDTO> execute(String branchId, String productId, int stock) {
        if (stock < 0) {
            log.warn("Validation failed: negative stock for product {}", productId);
            return Mono.error(new IllegalArgumentException("Product stock must not be negative"));
        }
        log.debug("Updating product {} stock to {} in branch {}", productId, stock, branchId);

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
                    product.updateStock(stock);
                    return franchiseRepository.save(franchise).thenReturn(product);
                })
                .doOnSuccess(product -> log.info("Product {} stock updated to {} in branch {}", productId, stock, branchId))
                .map(product -> new ProductDTO(product.getId(), product.getName(), product.getStock()));
    }
}
