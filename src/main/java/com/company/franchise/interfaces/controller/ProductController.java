package com.company.franchise.interfaces.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.company.franchise.application.usecase.AddProductUseCase;
import com.company.franchise.application.usecase.DeleteProductUseCase;
import com.company.franchise.application.usecase.UpdateProductNameUseCase;
import com.company.franchise.application.usecase.UpdateProductStockUseCase;
import com.company.franchise.interfaces.request.CreateProductRequest;
import com.company.franchise.interfaces.request.UpdateProductNameRequest;
import com.company.franchise.interfaces.request.UpdateProductStockRequest;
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
    private final UpdateProductStockUseCase updateProductStockUseCase;
    private final UpdateProductNameUseCase updateProductNameUseCase;
    private final DeleteProductUseCase deleteProductUseCase;

    public ProductController(AddProductUseCase addProductUseCase,
                             UpdateProductStockUseCase updateProductStockUseCase,
                             UpdateProductNameUseCase updateProductNameUseCase,
                             DeleteProductUseCase deleteProductUseCase) {
        this.addProductUseCase = addProductUseCase;
        this.updateProductStockUseCase = updateProductStockUseCase;
        this.updateProductNameUseCase = updateProductNameUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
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

    @PutMapping(value = "/{productId}/stock", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update product stock",
               description = "Updates the stock of an existing product",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<ProductResponse> updateProductStock(
            @Parameter(description = "Branch ID") @PathVariable String branchId,
            @Parameter(description = "Product ID") @PathVariable String productId,
            @Valid @RequestBody UpdateProductStockRequest request) {
        log.info("→ PUT /api/branches/{}/products/{}/stock — stock: {}", branchId, productId, request.stock());
        return updateProductStockUseCase.execute(branchId, productId, request.stock())
                .doOnSuccess(dto -> log.info("← 200 OK — product {} stock updated to {}", productId, dto.stock()))
                .map(dto -> new ProductResponse(dto.id(), dto.name(), dto.stock()));
    }

    @PutMapping(value = "/{productId}/name", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update product name",
               description = "Updates the name of an existing product",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<ProductResponse> updateProductName(
            @Parameter(description = "Branch ID") @PathVariable String branchId,
            @Parameter(description = "Product ID") @PathVariable String productId,
            @Valid @RequestBody UpdateProductNameRequest request) {
        log.info("→ PUT /api/branches/{}/products/{}/name — name: {}", branchId, productId, request.name());
        return updateProductNameUseCase.execute(branchId, productId, request.name())
                .doOnSuccess(dto -> log.info("← 200 OK — product {} name updated to '{}'", productId, dto.name()))
                .map(dto -> new ProductResponse(dto.id(), dto.name(), dto.stock()));
    }

    @DeleteMapping(value = "/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a product",
               description = "Removes a product from a branch",
               security = {@SecurityRequirement(name = "bearerAuth")})
    public Mono<Void> deleteProduct(
            @Parameter(description = "Branch ID") @PathVariable String branchId,
            @Parameter(description = "Product ID") @PathVariable String productId) {
        log.info("→ DELETE /api/branches/{}/products/{}", branchId, productId);
        return deleteProductUseCase.execute(branchId, productId)
                .doOnSuccess(v -> log.info("← 204 NO CONTENT — product {} deleted from branch {}", productId, branchId));
    }
}
