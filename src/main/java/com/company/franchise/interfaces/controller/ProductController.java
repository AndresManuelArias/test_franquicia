package com.company.franchise.interfaces.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.company.franchise.application.usecase.AddProductUseCase;
import com.company.franchise.interfaces.request.CreateProductRequest;
import com.company.franchise.interfaces.response.ProductResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/branches/{branchId}/products")
@Tag(name = "Products", description = "Product management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final AddProductUseCase addProductUseCase;

    public ProductController(AddProductUseCase addProductUseCase) {
        this.addProductUseCase = addProductUseCase;
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a product to a branch",
               description = "Creates a new product within an existing branch",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<ProductResponse> addProduct(
            @Parameter(description = "Branch ID") @PathVariable String branchId,
            @Valid @RequestBody CreateProductRequest request) {
        log.info("→ POST /api/branches/{}/products — name: {}, stock: {}", branchId, request.name(), request.stock());
        return addProductUseCase.execute(branchId, request.name(), request.stock())
                .doOnSuccess(dto -> log.info("← 201 CREATED — product created with id: {} for branch {}",
                        dto.id(), branchId))
                .map(dto -> new ProductResponse(dto.id(), dto.name(), dto.stock()));
    }
}
