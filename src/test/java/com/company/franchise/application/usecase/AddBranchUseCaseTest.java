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

import com.company.franchise.domain.exception.FranchiseNotFoundException;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class AddBranchUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private AddBranchUseCase addBranchUseCase;

    @BeforeEach
    void setUp() {
        addBranchUseCase = new AddBranchUseCase(franchiseRepository);
    }

    @Test
    void shouldAddBranchSuccessfully() {
        var franchiseId = "franchise-1";
        var branchName = "Branch Center";
        var franchise = Franchise.builder()
                .id(franchiseId).name("Main Franchise")
                .createdAt(LocalDateTime.now())
                .branches(new ArrayList<>())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        var result = addBranchUseCase.execute(franchiseId, branchName);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.name().equals(branchName) && dto.id() != null)
                .verifyComplete();

        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var franchiseId = "non-existent";
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

        var result = addBranchUseCase.execute(franchiseId, "Branch");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof FranchiseNotFoundException
                        && e.getMessage().contains(franchiseId))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsBlank() {
        var result = addBranchUseCase.execute("123", "");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsNull() {
        var result = addBranchUseCase.execute("123", null);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }
}
