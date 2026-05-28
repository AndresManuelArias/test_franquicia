package com.company.franchise.interfaces.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.company.franchise.application.usecase.AddBranchUseCase;
import com.company.franchise.application.usecase.UpdateBranchNameUseCase;
import com.company.franchise.interfaces.request.CreateBranchRequest;
import com.company.franchise.interfaces.request.UpdateBranchRequest;
import com.company.franchise.interfaces.response.BranchResponse;
import com.company.franchise.interfaces.response.ProductResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches")
@Tag(name = "Sucursales", description = "Endpoints para gestión de sucursales")
@SecurityRequirement(name = "bearerAuth")
public class BranchController {

    private static final Logger log = LoggerFactory.getLogger(BranchController.class);

    private final AddBranchUseCase addBranchUseCase;
    private final UpdateBranchNameUseCase updateBranchNameUseCase;

    public BranchController(AddBranchUseCase addBranchUseCase, UpdateBranchNameUseCase updateBranchNameUseCase) {
        this.addBranchUseCase = addBranchUseCase;
        this.updateBranchNameUseCase = updateBranchNameUseCase;
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar una sucursal a una franquicia",
               description = "Crea una nueva sucursal dentro de una franquicia existente",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<BranchResponse> addBranch(
            @Parameter(description = "ID de la franquicia") @PathVariable String franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        log.info("→ POST /api/franchises/{}/branches — name: {}", franchiseId, request.name());
        return addBranchUseCase.execute(franchiseId, request.name())
                .doOnSuccess(dto -> log.info("← 201 CREATED — branch created with id: {} for franchise {}",
                        dto.id(), franchiseId))
                .map(this::toBranchResponse);
    }

    @PutMapping(value = "/{branchId}/name", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Actualizar nombre de la sucursal",
               description = "Actualiza el nombre de una sucursal existente por su ID",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<BranchResponse> updateBranchName(
            @Parameter(description = "ID de la franquicia") @PathVariable String franchiseId,
            @Parameter(description = "ID de la sucursal") @PathVariable String branchId,
            @Valid @RequestBody UpdateBranchRequest request) {
        log.info("→ PUT /api/franchises/{}/branches/{}/name — new name: {}", franchiseId, branchId, request.name());
        return updateBranchNameUseCase.execute(franchiseId, branchId, request.name())
                .doOnSuccess(dto -> log.info("← 200 OK — branch {} name updated to '{}'", branchId, dto.name()))
                .map(this::toBranchResponse);
    }

    private BranchResponse toBranchResponse(com.company.franchise.application.dto.BranchDTO dto) {
        var products = dto.products().stream()
                .map(p -> new ProductResponse(p.id(), p.name(), p.stock()))
                .toList();
        return new BranchResponse(dto.id(), dto.name(), products);
    }
}
