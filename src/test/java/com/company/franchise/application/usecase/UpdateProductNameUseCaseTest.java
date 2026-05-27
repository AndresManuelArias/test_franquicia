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
class UpdateProductNameUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private UpdateProductNameUseCase updateProductNameUseCase;

    @BeforeEach
    void setUp() {
        updateProductNameUseCase = new UpdateProductNameUseCase(franchiseRepository);
    }

    @Test
    void shouldUpdateProductNameSuccessfully() {
        var branchId = "branch-1";
        var productId = "product-1";
        var newName = "Updated Product";
        var product = new Product(productId, "Old Product", 10);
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

        var result = updateProductNameUseCase.execute(branchId, productId, newName);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.id().equals(productId) && dto.name().equals(newName))
                .verifyComplete();

        verify(franchiseRepository).findFranchiseByBranchId(branchId);
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var branchId = "non-existent";
        when(franchiseRepository.findFranchiseByBranchId(branchId)).thenReturn(Mono.empty());

        var result = updateProductNameUseCase.execute(branchId, "product-1", "New Name");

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

        var result = updateProductNameUseCase.execute(branchId, "product-1", "New Name");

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

        var result = updateProductNameUseCase.execute(branchId, productId, "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof ProductNotFoundException
                        && e.getMessage().contains(productId))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsBlank() {
        var result = updateProductNameUseCase.execute("branch-1", "product-1", "");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsNull() {
        var result = updateProductNameUseCase.execute("branch-1", "product-1", null);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }
}
