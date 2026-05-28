package com.company.franchise.application.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import com.company.franchise.application.dto.BranchDTO;
import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.application.dto.PagedResult;
import com.company.franchise.application.dto.ProductDTO;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class GetAllFranchisesUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetAllFranchisesUseCase.class);

    private final FranchiseRepository franchiseRepository;

    public GetAllFranchisesUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<PagedResult<FranchiseDTO>> execute(int page, int size) {
        var pageSafe = Math.max(0, page);
        var sizeSafe = Math.max(1, Math.min(size, 100));

        log.debug("Fetching franchises — page: {}, size: {}", pageSafe, sizeSafe);

        return Mono.zip(
                franchiseRepository.findAll(pageSafe, sizeSafe)
                        .map(this::toDTO)
                        .collectList(),
                franchiseRepository.count())
                .doOnNext(tuple -> log.info("Found {} franchises (total: {})", tuple.getT1().size(), tuple.getT2()))
                .map(tuple -> PagedResult.of(tuple.getT1(), pageSafe, sizeSafe, tuple.getT2()));
    }

    private FranchiseDTO toDTO(Franchise f) {
        var branches = f.getBranches().stream()
                .map(this::toBranchDTO)
                .toList();
        return new FranchiseDTO(f.getId(), f.getName(), f.getCreatedAt(), branches);
    }

    private BranchDTO toBranchDTO(Branch branch) {
        var products = branch.getProducts().stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getStock()))
                .toList();
        return new BranchDTO(branch.getId(), branch.getName(), products);
    }
}
