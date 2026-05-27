package com.company.franchise.application.usecase;

import static org.mockito.ArgumentMatchers.any;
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

import com.company.franchise.domain.exception.BranchNotFoundException;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.exception.ProductNotFoundException;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.model.Product;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class UpdateProductStockUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private UpdateProductStockUseCase updateProductStockUseCase;

    @BeforeEach
    void setUp() {
        updateProductStockUseCase = new UpdateProductStockUseCase(franchiseRepository);
    }

    @Test
    void shouldUpdateProductStockSuccessfully() {
        var branchId = "branch-1";
        var productId = "product-1";
        var newStock = 20;
        var product = new Product(productId, "Product A", 10);
        var products = new ArrayList<>(List.of(product));
        var branch = Branch.builder().id(branchId).name("Branch").products(products).build();
        var branches = new ArrayList<>(List.of(branch));
        var franchise = Franchise.builder()
                .id("franchise-1").name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(branches)
                .build();

        when(franchiseRepository.findFranchiseByBranchId(branchId)).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        var result = updateProductStockUseCase.execute(branchId, productId, newStock);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.id().equals(productId) && dto.stock() == newStock)
                .verifyComplete();

        verify(franchiseRepository).findFranchiseByBranchId(branchId);
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var branchId = "non-existent";
        when(franchiseRepository.findFranchiseByBranchId(branchId)).thenReturn(Mono.empty());

        var result = updateProductStockUseCase.execute(branchId, "product-1", 10);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof FranchiseNotFoundException)
                .verify();
    }

    @Test
    void shouldReturnErrorWhenBranchNotFound() {
        var branchId = "orphan-branch";
        var franchise = Franchise.builder()
                .id("franchise-1").name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(new ArrayList<>())
                .build();

        when(franchiseRepository.findFranchiseByBranchId(branchId)).thenReturn(Mono.just(franchise));

        var result = updateProductStockUseCase.execute(branchId, "product-1", 10);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof BranchNotFoundException
                        && e.getMessage().contains(branchId))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenProductNotFound() {
        var branchId = "branch-1";
        var productId = "non-existent";
        var branch = Branch.builder().id(branchId).name("Branch").products(new ArrayList<>()).build();
        var branches = new ArrayList<>(List.of(branch));
        var franchise = Franchise.builder()
                .id("franchise-1").name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(branches)
                .build();

        when(franchiseRepository.findFranchiseByBranchId(branchId)).thenReturn(Mono.just(franchise));

        var result = updateProductStockUseCase.execute(branchId, productId, 10);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof ProductNotFoundException
                        && e.getMessage().contains(productId))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenStockIsNegative() {
        var result = updateProductStockUseCase.execute("branch-1", "product-1", -1);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("stock"))
                .verify();
    }
}
