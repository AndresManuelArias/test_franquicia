package com.company.franchise.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.company.franchise.application.dto.FranchiseDTO;
import com.company.franchise.domain.model.Franchise;
import com.company.franchise.domain.repository.FranchiseRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class CreateFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private CreateFranchiseUseCase createFranchiseUseCase;

    @BeforeEach
    void setUp() {
        createFranchiseUseCase = new CreateFranchiseUseCase(franchiseRepository);
    }

    @Test
    void shouldCreateFranchiseSuccessfully() {
        var name = "Franchise Test";
        var savedFranchise = Franchise.create(name);
        var franchiseWithId = Franchise.builder()
                .id(savedFranchise.getId())
                .name(savedFranchise.getName())
                .createdAt(savedFranchise.getCreatedAt())
                .build();

        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(franchiseWithId));

        var result = createFranchiseUseCase.execute(name);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.name().equals(name) && dto.id() != null)
                .verifyComplete();

        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void shouldReturnErrorWhenNameIsEmpty() {
        var result = createFranchiseUseCase.execute("");

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof IllegalArgumentException
                        && throwable.getMessage().contains("name"))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsNull() {
        var result = createFranchiseUseCase.execute(null);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof IllegalArgumentException
                        && throwable.getMessage().contains("name"))
                .verify();
    }
}
