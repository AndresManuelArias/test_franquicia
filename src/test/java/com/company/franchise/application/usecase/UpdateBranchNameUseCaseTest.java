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
class UpdateBranchNameUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private UpdateBranchNameUseCase updateBranchNameUseCase;

    @BeforeEach
    void setUp() {
        updateBranchNameUseCase = new UpdateBranchNameUseCase(franchiseRepository);
    }

    @Test
    void shouldUpdateBranchNameSuccessfully() {
        var franchiseId = "franchise-1";
        var branchId = "branch-1";
        var newName = "Updated Branch";
        var branch = Branch.builder().id(branchId).name("Old Branch").products(new ArrayList<>()).build();
        var branches = new ArrayList<Branch>();
        branches.add(branch);
        var franchise = Franchise.builder()
                .id(franchiseId).name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(branches)
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        var result = updateBranchNameUseCase.execute(franchiseId, branchId, newName);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.id().equals(branchId) && dto.name().equals(newName))
                .verifyComplete();

        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var franchiseId = "non-existent";
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

        var result = updateBranchNameUseCase.execute(franchiseId, "branch-1", "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof FranchiseNotFoundException
                        && e.getMessage().contains(franchiseId))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenBranchNotFoundInFranchise() {
        var franchiseId = "franchise-1";
        var branchId = "orphan-branch";
        var franchise = Franchise.builder()
                .id(franchiseId).name("Franchise")
                .createdAt(LocalDateTime.now())
                .branches(new ArrayList<>())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(franchise));

        var result = updateBranchNameUseCase.execute(franchiseId, branchId, "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof BranchNotFoundException
                        && e.getMessage().contains(branchId))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsBlank() {
        var result = updateBranchNameUseCase.execute("franchise-1", "branch-1", "");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsNull() {
        var result = updateBranchNameUseCase.execute("franchise-1", "branch-1", null);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }
}
