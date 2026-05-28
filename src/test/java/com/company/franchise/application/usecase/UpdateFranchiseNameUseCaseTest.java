package com.company.franchise.application.usecase;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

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
class UpdateFranchiseNameUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    @BeforeEach
    void setUp() {
        updateFranchiseNameUseCase = new UpdateFranchiseNameUseCase(franchiseRepository);
    }

    @Test
    void shouldUpdateFranchiseNameSuccessfully() {
        var id = "123";
        var newName = "Updated Franchise";
        var existing = Franchise.builder()
                .id(id).name("Old Name").createdAt(LocalDateTime.now()).build();
        var updated = Franchise.builder()
                .id(id).name(newName).createdAt(existing.getCreatedAt()).build();

        when(franchiseRepository.findById(id)).thenReturn(Mono.just(existing));
        when(franchiseRepository.save(existing)).thenReturn(Mono.just(updated));

        var result = updateFranchiseNameUseCase.execute(id, newName);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.id().equals(id) && dto.name().equals(newName))
                .verifyComplete();

        verify(franchiseRepository).findById(id);
        verify(franchiseRepository).save(existing);
    }

    @Test
    void shouldReturnErrorWhenFranchiseNotFound() {
        var id = "non-existent";
        when(franchiseRepository.findById(id)).thenReturn(Mono.empty());

        var result = updateFranchiseNameUseCase.execute(id, "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof FranchiseNotFoundException
                        && e.getMessage().contains(id))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsBlank() {
        var result = updateFranchiseNameUseCase.execute("123", "");

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }

    @Test
    void shouldReturnErrorWhenNameIsNull() {
        var result = updateFranchiseNameUseCase.execute("123", null);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof IllegalArgumentException
                        && e.getMessage().contains("name"))
                .verify();
    }
}
