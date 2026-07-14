package br.com.fiap.restaurante.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restauranteOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurante API - Fase 2")
                        .description("Sistema compartilhado de gestao para restaurantes. " +
                                "Fase 2: gestao de tipos de usuario (CRUD), cadastro de restaurantes e " +
                                "itens de cardapio, alem do cadastro de usuarios da Fase 1. " +
                                "Erros padronizados em RFC 7807 (ProblemDetail).")
                        .version("v2")
                        .contact(new Contact().name("Equipe FIAP").email("contato@fiap.com.br"))
                        .license(new License().name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local")
                ));
    }
}
