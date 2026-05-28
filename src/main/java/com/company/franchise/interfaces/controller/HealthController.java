package com.company.franchise.interfaces.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@Tag(name = "Health", description = "Endpoints de salud de la aplicación")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Verificar estado de la aplicación", 
               description = "Retorna el estado actual del servicio")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", 
                    description = "Servicio disponible",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(example = "{\"status\": \"UP\", \"service\": \"franchise-api\"}")))
    })
    public Mono<Map<String, String>> health() {

        return Mono.just(
            Map.of(
                "status", "UP",
                "service", "franchise-api"
            )
        );
    }
}