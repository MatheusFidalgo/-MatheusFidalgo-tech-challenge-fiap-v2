package br.com.fiap.restaurante.infrastructure.config;

import br.com.fiap.restaurante.application.service.UserService;
import br.com.fiap.restaurante.domain.port.out.PasswordEncoderPort;
import br.com.fiap.restaurante.domain.port.out.UserRepositoryPort;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.UserEntityMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring manual entre dominio/aplicacao e infraestrutura.
 * O dominio e application sao POJOs - aqui Spring monta o grafo.
 */
@Configuration
public class BeanConfig {

    @Bean
    public UserEntityMapper userEntityMapper() {
        return new UserEntityMapper();
    }

    @Bean
    public UserService userService(UserRepositoryPort userRepositoryPort,
                                   PasswordEncoderPort passwordEncoderPort) {
        return new UserService(userRepositoryPort, passwordEncoderPort);
    }
}
