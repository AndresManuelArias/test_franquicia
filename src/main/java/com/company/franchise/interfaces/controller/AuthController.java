package com.company.franchise.interfaces.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.franchise.application.service.JwtService;
import com.company.franchise.interfaces.dto.LoginRequest;
import com.company.franchise.interfaces.dto.TokenResponse;
import com.company.franchise.interfaces.dto.TokenValidationResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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

    @GetMapping("/validate")
    @Operation(summary = "Validar token JWT", 
               description = "Valida si un token JWT es válido y no está expirado",
               security = {@SecurityRequirement(name = "bearerAuth")})
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", 
                    description = "Token válido",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = TokenValidationResponse.class))),
        @ApiResponse(responseCode = "400", 
                    description = "Token inválido o expirado")
    })
    public Mono<ResponseEntity<TokenValidationResponse>> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        
        return Mono.fromCallable(() -> {
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.badRequest()
                        .body(new TokenValidationResponse(false, "Authorization header with Bearer token is required"));
            }

            String token = authorizationHeader.substring(7);

            try {
                jwtService.validateToken(token);
                return ResponseEntity.ok(new TokenValidationResponse(true, "Token is valid and not expired"));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new TokenValidationResponse(false, "Token is invalid or expired"));
            }
        });
    }
}
