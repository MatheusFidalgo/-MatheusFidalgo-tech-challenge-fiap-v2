package br.com.fiap.restaurante.infrastructure.config;

import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.out.UserTypeRepositoryPort;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

/**
 * Popula tipos de usuario padrao na primeira execucao (Cliente e Dono de Restaurante).
 * Desativado no profile de teste para nao interferir nos cenarios.
 */
@Configuration
@Profile("!test")
public class DataSeeder {

    @Bean
    public CommandLineRunner seedUserTypes(UserTypeRepositoryPort repository) {
        return args -> {
            for (String name : List.of("Cliente", "Dono de Restaurante")) {
                if (!repository.existsByNameIgnoreCase(name)) {
                    repository.save(UserType.of(name));
                }
            }
        };
    }
}
