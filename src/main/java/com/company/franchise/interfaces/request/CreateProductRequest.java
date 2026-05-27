package com.company.franchise.interfaces.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateProductRequest(
        @NotBlank(message = "Product name is required") String name,
        @Min(value = 0, message = "Stock must not be negative") int stock) {
}
