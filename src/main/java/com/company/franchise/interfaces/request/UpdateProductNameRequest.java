package com.company.franchise.interfaces.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateProductNameRequest(
        @NotBlank(message = "Product name is required") String name) {
}
