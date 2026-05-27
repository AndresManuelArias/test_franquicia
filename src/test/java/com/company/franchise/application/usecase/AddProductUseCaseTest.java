package com.company.franchise.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.company.franchise.domain.exception.BranchNotFoundException;
import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.model.Branch;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class AddProductUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private AddProductUseCase addProductUseCase;

    @BeforeEach
    void setUp() {
        addProductUseCase = new AddProductUseCase(franchiseRepository);
    }

    @Test
    void shouldAddProductSuccessfully() {
        var branchId = "branch-1";
        var productName = "Product A";
        var stock = 10;
        var branch = Branch.builder().id(branchId).name("Branch").products(new ArrayList<>()).build();
        var branches = new ArrayList<Branch>();
        branches.add(branch);
        var franchise = Franchise.builder()
                .id("franchise-1").name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(branches)
                .build();

        when(franchiseRepository.findFranchiseByBranchId(branchId)).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        var result = addProductUseCase.execute(branchId, productName, stock);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.name().equals(productName) && dto.id() != null && dto.stock() == stock)
                .verifyComplete();

        verify(franchiseRepository).findFranchiseByBranchId(branchId);
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var branchId = "non-existent";
        when(franchiseRepository.findFranchiseByBranchId(branchId)).thenReturn(Mono.empty());

        var result = addProductUseCase.execute(branchId, "Product", 5);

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

        var result = addProductUseCase.execute(branchId, "Product", 5);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof BranchNotFoundException
                        && e.getMessage().contains(branchId))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsBlank() {
        var result = addProductUseCase.execute("branch-1", "", 5);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenStockIsNegative() {
        var result = addProductUseCase.execute("branch-1", "Product", -1);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("stock"))
                .verify();
    }
}
