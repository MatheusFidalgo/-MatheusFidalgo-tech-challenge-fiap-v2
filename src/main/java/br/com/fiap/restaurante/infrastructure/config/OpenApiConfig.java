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
                        .title("Restaurante API - Fase 1")
                        .description("Sistema compartilhado de gestao para restaurantes. " +
                                "Endpoints de cadastro, atualizacao, busca e validacao de login de usuarios " +
                                "(clientes e donos de restaurante). Erros padronizados em RFC 7807 (ProblemDetail).")
                        .version("v1")
                        .contact(new Contact().name("Equipe FIAP").email("contato@fiap.com.br"))
                        .license(new License().name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local")
                ));
    }
}
