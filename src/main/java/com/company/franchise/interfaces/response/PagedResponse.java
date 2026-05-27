package com.company.franchise.interfaces.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Paginated response wrapper")
public record PagedResponse<T>(
        @Schema(description = "List of items for the current page") List<T> content,
        @Schema(description = "Current page number (0-based)", example = "0") int page,
        @Schema(description = "Number of items per page", example = "10") int size,
        @Schema(description = "Total number of elements", example = "50") long totalElements,
        @Schema(description = "Total number of pages", example = "5") int totalPages) {
}
