package com.company.franchise.application.usecase;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.model.Product;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GetFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private GetFranchiseUseCase getFranchiseUseCase;

    @BeforeEach
    void setUp() {
        getFranchiseUseCase = new GetFranchiseUseCase(franchiseRepository);
    }

    @Test
    void shouldReturnFranchiseWithBranchesAndProducts() {
        var franchiseId = "franchise-1";
        var branch = Branch.builder().id("b1").name("Branch")
                .products(List.of(new Product("p1", "Product A", 10)))
                .build();
        var franchise = Franchise.builder()
                .id(franchiseId).name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(List.of(branch))
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(franchise));

        var result = getFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.id().equals(franchiseId)
                        && dto.name().equals("Franchise")
                        && dto.branches().size() == 1
                        && dto.branches().get(0).products().size() == 1)
                .verifyComplete();

        verify(franchiseRepository).findById(franchiseId);
    }

    @Test
    void shouldReturnFranchiseWithNoBranches() {
        var franchiseId = "franchise-1";
        var franchise = Franchise.builder()
                .id(franchiseId).name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(new ArrayList<>())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(franchise));

        var result = getFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.branches().isEmpty())
                .verifyComplete();
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var franchiseId = "non-existent";
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

        var result = getFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof FranchiseNotFoundException
                        && e.getMessage().contains(franchiseId))
                .verify();
    }
}
