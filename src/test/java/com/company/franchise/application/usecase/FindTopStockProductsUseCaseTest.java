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
class FindTopStockProductsUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private FindTopStockProductsUseCase findTopStockProductsUseCase;

    @BeforeEach
    void setUp() {
        findTopStockProductsUseCase = new FindTopStockProductsUseCase(franchiseRepository);
    }

    @Test
    void shouldReturnTopStockProductForEachBranch() {
        var franchiseId = "franchise-1";
        var branch1 = Branch.builder().id("b1").name("Branch 1")
                .products(List.of(
                        new Product("p1", "Product A", 10),
                        new Product("p2", "Product B", 25)))
                .build();
        var branch2 = Branch.builder().id("b2").name("Branch 2")
                .products(List.of(
                        new Product("p3", "Product C", 5),
                        new Product("p4", "Product D", 30),
                        new Product("p5", "Product E", 15)))
                .build();
        var franchise = Franchise.builder()
                .id(franchiseId).name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(List.of(branch1, branch2))
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(franchise));

        var result = findTopStockProductsUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectNextMatches(list -> list.size() == 2
                        && list.get(0).branchId().equals("b1")
                        && list.get(0).topProduct().name().equals("Product B")
                        && list.get(0).topProduct().stock() == 25
                        && list.get(1).branchId().equals("b2")
                        && list.get(1).topProduct().name().equals("Product D")
                        && list.get(1).topProduct().stock() == 30)
                .verifyComplete();

        verify(franchiseRepository).findById(franchiseId);
    }

    @Test
    void shouldHandleBranchWithNoProducts() {
        var franchiseId = "franchise-1";
        var branch = Branch.builder().id("b1").name("Empty Branch").products(new ArrayList<>()).build();
        var franchise = Franchise.builder()
                .id(franchiseId).name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(List.of(branch))
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(franchise));

        var result = findTopStockProductsUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectNextMatches(list -> list.size() == 1
                        && list.get(0).topProduct() == null)
                .verifyComplete();
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var franchiseId = "non-existent";
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

        var result = findTopStockProductsUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof FranchiseNotFoundException
                        && e.getMessage().contains(franchiseId))
                .verify();
    }
}
