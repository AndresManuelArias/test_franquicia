package com.company.franchise.interfaces.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.company.franchise.application.usecase.CreateFranchiseUseCase;
import com.company.franchise.application.usecase.FindTopStockProductsUseCase;
import com.company.franchise.application.usecase.GetAllFranchisesUseCase;
import com.company.franchise.application.usecase.GetFranchiseUseCase;
import com.company.franchise.application.usecase.UpdateFranchiseNameUseCase;
import com.company.franchise.interfaces.request.CreateFranchiseRequest;
import com.company.franchise.interfaces.request.UpdateFranchiseRequest;
import com.company.franchise.interfaces.response.BranchResponse;
import com.company.franchise.interfaces.response.FranchiseResponse;
import com.company.franchise.interfaces.response.PagedResponse;
import com.company.franchise.interfaces.response.ProductResponse;
import com.company.franchise.interfaces.response.TopStockProductResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
@Tag(name = "Franquicias", description = "Endpoints para gestión de franquicias")
@SecurityRequirement(name = "bearerAuth")
public class FranchiseController {

    private static final Logger log = LoggerFactory.getLogger(FranchiseController.class);

    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final GetAllFranchisesUseCase getAllFranchisesUseCase;
    private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;
    private final GetFranchiseUseCase getFranchiseUseCase;
    private final FindTopStockProductsUseCase findTopStockProductsUseCase;

    public FranchiseController(
            CreateFranchiseUseCase createFranchiseUseCase,
            GetAllFranchisesUseCase getAllFranchisesUseCase,
            UpdateFranchiseNameUseCase updateFranchiseNameUseCase,
            GetFranchiseUseCase getFranchiseUseCase,
            FindTopStockProductsUseCase findTopStockProductsUseCase) {
        this.createFranchiseUseCase = createFranchiseUseCase;
        this.getAllFranchisesUseCase = getAllFranchisesUseCase;
        this.updateFranchiseNameUseCase = updateFranchiseNameUseCase;
        this.getFranchiseUseCase = getFranchiseUseCase;
        this.findTopStockProductsUseCase = findTopStockProductsUseCase;
    }

    private FranchiseResponse toResponse(com.company.franchise.application.dto.FranchiseDTO dto) {
        var branches = dto.branches().stream()
                .map(this::toBranchResponse)
                .toList();
        return new FranchiseResponse(dto.id(), dto.name(), dto.createdAt(), branches);
    }

    private BranchResponse toBranchResponse(com.company.franchise.application.dto.BranchDTO dto) {
        var products = dto.products().stream()
                .map(p -> new ProductResponse(p.id(), p.name(), p.stock()))
                .toList();
        return new BranchResponse(dto.id(), dto.name(), products);
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una nueva franquicia", description = "Crea una franquicia con el nombre proporcionado",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<FranchiseResponse> createFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        log.info("→ POST /api/franchises — name: {}", request.name());
        return createFranchiseUseCase.execute(request.name())
                .doOnSuccess(dto -> log.info("← 201 CREATED — franchise created with id: {}", dto.id()))
                .map(this::toResponse);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar todas las franquicias con paginación",
               description = "Devuelve una lista paginada de franquicias ordenadas por nombre",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<PagedResponse<FranchiseResponse>> listFranchises(
            @Parameter(description = "Número de página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página (máx. 100)", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        log.info("→ GET /api/franchises — page: {}, size: {}", page, size);
        return getAllFranchisesUseCase.execute(page, size)
                .doOnNext(result -> log.info("← 200 OK — {} items (total: {}, page: {}/{})",
                        result.content().size(), result.totalElements(), result.page() + 1, result.totalPages()))
                .map(result -> new PagedResponse<>(
                        result.content().stream()
                                .map(this::toResponse)
                                .toList(),
                        result.page(),
                        result.size(),
                        result.totalElements(),
                        result.totalPages()));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Obtener franquicia por ID",
               description = "Devuelve una franquicia con sus sucursales y productos",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<FranchiseResponse> getFranchise(
            @Parameter(description = "ID de la franquicia") @PathVariable String id) {
        log.info("→ GET /api/franchises/{}", id);
        return getFranchiseUseCase.execute(id)
                .doOnSuccess(dto -> log.info("← 200 OK — franchise {} ({} branches)", id, dto.branches().size()))
                .map(this::toResponse);
    }

    @PutMapping(value = "/{id}/name", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Actualizar nombre de la franquicia",
               description = "Actualiza el nombre de una franquicia existente por su ID",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<FranchiseResponse> updateFranchiseName(
            @Parameter(description = "ID de la franquicia") @PathVariable String id,
            @Valid @RequestBody UpdateFranchiseRequest request) {
        log.info("→ PUT /api/franchises/{}/name — new name: {}", id, request.name());
        return updateFranchiseNameUseCase.execute(id, request.name())
                .doOnSuccess(dto -> log.info("← 200 OK — franchise {} name updated to '{}'", id, dto.name()))
                .map(this::toResponse);
    }

    @GetMapping(value = "/{id}/top-stock-products", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Obtener producto con mayor stock por sucursal",
               description = "Devuelve el producto con mayor stock para cada sucursal de una franquicia",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<java.util.List<TopStockProductResponse>> getTopStockProducts(
            @Parameter(description = "ID de la franquicia") @PathVariable String id) {
        log.info("→ GET /api/franchises/{}/top-stock-products", id);
        return findTopStockProductsUseCase.execute(id)
                .doOnSuccess(list -> log.info("← 200 OK — {} branches processed for franchise {}", list.size(), id))
                .map(list -> list.stream()
                        .map(dto -> new TopStockProductResponse(
                                dto.branchId(),
                                dto.branchName(),
                                dto.topProduct() != null
                                        ? new ProductResponse(dto.topProduct().id(), dto.topProduct().name(), dto.topProduct().stock())
                                        : null))
                        .toList());
    }
}
