package com.company.franchise.interfaces.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.franchise.application.service.JwtService;
import com.company.franchise.interfaces.dto.LoginRequest;
import com.company.franchise.interfaces.dto.TokenResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints de autenticación y generación de tokens JWT")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Generar token JWT", 
               description = "Genera un token JWT para acceder a los endpoints protegidos. El token tiene una duración configurable.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", 
                    description = "Token generado exitosamente",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = TokenResponse.class))),
        @ApiResponse(responseCode = "400", 
                    description = "Datos de entrada inválidos")
    })
    public Mono<ResponseEntity<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        
        return Mono.fromCallable(() -> {
            
            Map<String, Object> claims = new HashMap<>();
            claims.put("username", request.getUsername());
            claims.put("type", "USER");
            String token = jwtService.generateToken(request.getUsername(), claims);
            long expiresIn = jwtService.getExpirationTime() / 1000;
            TokenResponse response = TokenResponse.builder()
                    .accessToken(token)
                    .tokenType("Bearer")
                    .expiresIn(expiresIn)
                    .username(request.getUsername())
                    .build();

            return ResponseEntity.ok(response);
        });
    }

    @PostMapping("/validate")
    @Operation(summary = "Validar token JWT", 
               description = "Valida si un token JWT es válido y no está expirado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", 
                    description = "Token válido",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", 
                    description = "Token inválido o expirado")
    })
    public Mono<ResponseEntity<Map<String, Object>>> validateToken(@RequestBody Map<String, String> request) {
        
        return Mono.fromCallable(() -> {
            String token = request.get("token");

            if (token == null || token.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("valid", false, "message", "Token is required"));
            }

            try {
                var claims = jwtService.validateToken(token);
                return ResponseEntity.ok(Map.of(
                        "valid", true,
                        "username", claims.getSubject(),
                        "expiresAt", claims.getExpiration().getTime()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("valid", false, "message", "Invalid or expired token"));
            }
        });
    }
}
