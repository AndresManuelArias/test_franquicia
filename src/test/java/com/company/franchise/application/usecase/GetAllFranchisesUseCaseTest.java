package com.company.franchise.application.usecase;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GetAllFranchisesUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private GetAllFranchisesUseCase getAllFranchisesUseCase;

    @BeforeEach
    void setUp() {
        getAllFranchisesUseCase = new GetAllFranchisesUseCase(franchiseRepository);
    }

    @Test
    void shouldReturnPagedFranchises() {
        var franchises = java.util.List.of(
                Franchise.builder().id("1").name("Franchise A").createdAt(LocalDateTime.now()).build(),
                Franchise.builder().id("2").name("Franchise B").createdAt(LocalDateTime.now()).build());

        when(franchiseRepository.findAll(anyInt(), anyInt())).thenReturn(Flux.fromIterable(franchises));
        when(franchiseRepository.count()).thenReturn(Mono.just(10L));

        var result = getAllFranchisesUseCase.execute(0, 2);

        StepVerifier.create(result)
                .expectNextMatches(page ->
                        page.content().size() == 2 &&
                        page.page() == 0 &&
                        page.size() == 2 &&
                        page.totalElements() == 10 &&
                        page.totalPages() == 5)
                .verifyComplete();

        verify(franchiseRepository).findAll(0, 2);
        verify(franchiseRepository).count();
    }

    @Test
    void shouldReturnEmptyPageWhenNoFranchises() {
        when(franchiseRepository.findAll(anyInt(), anyInt())).thenReturn(Flux.empty());
        when(franchiseRepository.count()).thenReturn(Mono.just(0L));

        var result = getAllFranchisesUseCase.execute(0, 10);

        StepVerifier.create(result)
                .expectNextMatches(page ->
                        page.content().isEmpty() &&
                        page.page() == 0 &&
                        page.totalElements() == 0 &&
                        page.totalPages() == 0)
                .verifyComplete();
    }

    @Test
    void shouldClampNegativePageToZero() {
        when(franchiseRepository.findAll(0, 10)).thenReturn(Flux.empty());
        when(franchiseRepository.count()).thenReturn(Mono.just(0L));

        var result = getAllFranchisesUseCase.execute(-1, 10);

        StepVerifier.create(result)
                .expectNextMatches(page -> page.page() == 0)
                .verifyComplete();
    }

    @Test
    void shouldClampSizeToMax100() {
        when(franchiseRepository.findAll(anyInt(), anyInt())).thenReturn(Flux.empty());
        when(franchiseRepository.count()).thenReturn(Mono.just(0L));

        var result = getAllFranchisesUseCase.execute(0, 999);

        StepVerifier.create(result)
                .expectNextMatches(page -> page.size() == 100)
                .verifyComplete();

        verify(franchiseRepository).findAll(0, 100);
    }
}
