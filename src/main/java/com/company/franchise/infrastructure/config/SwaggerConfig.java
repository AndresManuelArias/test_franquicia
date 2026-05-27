package com.company.franchise.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .addServersItem(new Server()
                .url("http://localhost:8080")
                .description("Development Server"))
            .addServersItem(new Server()
                .url("https://api.example.com")
                .description("Production Server"))
            .info(new Info()
                .title("Franchise API")
                .version("1.0.0")
                .description("API REST para gestión de franquicias, sucursales y productos"));
    }
}
