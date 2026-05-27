package com.company.franchise.application.usecase;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.franchise.application.dto.BranchDTO;
import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class GetFranchiseUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetFranchiseUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public GetFranchiseUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<FranchiseDTO> execute(String id) {
        log.debug("Finding franchise by id: {}", id);

        return franchiseRepository.findById(id)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(id)))
                .doOnSuccess(franchise -> log.info("Franchise found: {} ({})", franchise.getName(), id))
                .map(franchise -> {
                    var branches = franchise.getBranches().stream()
                            .map(b -> new BranchDTO(b.getId(), b.getName(),
                                    b.getProducts().stream()
                                            .map(p -> new ProductDTO(p.getId(), p.getName(), p.getStock()))
                                            .toList()))
                            .toList();
                    return new FranchiseDTO(franchise.getId(), franchise.getName(), franchise.getCreatedAt(), branches);
                });
    }
}
