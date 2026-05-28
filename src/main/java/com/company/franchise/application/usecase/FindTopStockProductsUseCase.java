package com.company.franchise.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.application.dto.TopStockProductDTO;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class FindTopStockProductsUseCase {

    private static final Logger log = LoggerFactory.getLogger(FindTopStockProductsUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public FindTopStockProductsUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<List<TopStockProductDTO>> execute(String franchiseId) {
        log.debug("Finding top stock products for franchise {}", franchiseId);

        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)))
                .map(franchise -> {
                    log.info("Found franchise {} with {} branches", franchiseId,
                            franchise.getBranches().size());
                    return franchise.getBranches().stream()
                            .map(branch -> {
                                var topProduct = branch.getProducts().stream()
                                        .max(Comparator.comparingInt(p -> p.getStock()))
                                        .orElse(null);
                                var productDTO = topProduct != null
                                        ? new ProductDTO(topProduct.getId(), topProduct.getName(), topProduct.getStock())
                                        : null;
                                return new TopStockProductDTO(branch.getId(), branch.getName(), productDTO);
                            })
                            .toList();
                });
    }
}
