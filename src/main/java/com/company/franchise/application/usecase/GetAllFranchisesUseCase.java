package com.company.franchise.application.usecase;

import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.application.dto.PagedResult;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;

public class GetAllFranchisesUseCase {

    private final FranchiseRepository franchiseRepository;

    public GetAllFranchisesUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<PagedResult<FranchiseDTO>> execute(int page, int size) {
        var pageSafe = Math.max(0, page);
        var sizeSafe = Math.max(1, Math.min(size, 100));

        return Mono.zip(
                franchiseRepository.findAll(pageSafe, sizeSafe)
                        .map(f -> new FranchiseDTO(f.getId(), f.getName(), f.getCreatedAt()))
                        .collectList(),
                franchiseRepository.count())
                .map(tuple -> PagedResult.of(tuple.getT1(), pageSafe, sizeSafe, tuple.getT2()));
    }
}
