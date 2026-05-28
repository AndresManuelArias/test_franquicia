package com.company.franchise.interfaces.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Contenedor de respuesta paginada")
public record PagedResponse<T>(
        @Schema(description = "Lista de elementos en la página actual") List<T> content,
        @Schema(description = "Número de página actual (base 0)", example = "0") int page,
        @Schema(description = "Número de elementos por página", example = "10") int size,
        @Schema(description = "Número total de elementos", example = "50") long totalElements,
        @Schema(description = "Número total de páginas", example = "5") int totalPages) {
}
