package com.fenix.platform.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger configuration.
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.servlet.context-path:/api}")
    private String contextPath;

    @Bean
    public OpenAPI fenixPlatformOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Fenix Multi-tenant Commerce Platform API")
                        .description("CRUD + search APIs for Organizations, Websites, Orders, Fulfillments, and Tracking. " +
                                     "Supports date-time range filtering and pagination.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Fenix Platform Team")
                                .email("platform@fenix.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080" + contextPath)
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.example.com")
                                .description("Production Server")
                ));
    }
}
