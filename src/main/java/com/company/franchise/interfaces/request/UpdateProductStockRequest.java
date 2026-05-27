package com.company.franchise.interfaces.request;

import jakarta.validation.constraints.Min;

public record UpdateProductStockRequest(
        @Min(value = 0, message = "Stock must not be negative") int stock) {
}
