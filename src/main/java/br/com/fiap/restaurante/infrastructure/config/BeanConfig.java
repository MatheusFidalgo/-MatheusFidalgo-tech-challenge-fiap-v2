package br.com.fiap.restaurante.infrastructure.config;

import br.com.fiap.restaurante.application.service.MenuItemService;
import br.com.fiap.restaurante.application.service.RestaurantService;
import br.com.fiap.restaurante.application.service.UserService;
import br.com.fiap.restaurante.application.service.UserTypeService;
import br.com.fiap.restaurante.domain.port.out.MenuItemRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.PasswordEncoderPort;
import br.com.fiap.restaurante.domain.port.out.RestaurantRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.UserRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.UserTypeRepositoryPort;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.MenuItemEntityMapper;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.RestaurantEntityMapper;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.UserEntityMapper;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.UserTypeEntityMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring manual entre dominio/aplicacao (POJOs) e infraestrutura.
 * Mantem as camadas internas livres de anotacoes Spring.
 */
@Configuration
public class BeanConfig {

    // ----- Mappers de persistencia -----
    @Bean
    public UserEntityMapper userEntityMapper() {
        return new UserEntityMapper();
    }

    @Bean
    public UserTypeEntityMapper userTypeEntityMapper() {
        return new UserTypeEntityMapper();
    }

    @Bean
    public RestaurantEntityMapper restaurantEntityMapper() {
        return new RestaurantEntityMapper();
    }

    @Bean
    public MenuItemEntityMapper menuItemEntityMapper() {
        return new MenuItemEntityMapper();
    }

    // ----- Services (use cases) -----
    @Bean
    public UserService userService(UserRepositoryPort userRepositoryPort,
                                   UserTypeRepositoryPort userTypeRepositoryPort,
                                   PasswordEncoderPort passwordEncoderPort) {
        return new UserService(userRepositoryPort, userTypeRepositoryPort, passwordEncoderPort);
    }

    @Bean
    public UserTypeService userTypeService(UserTypeRepositoryPort userTypeRepositoryPort) {
        return new UserTypeService(userTypeRepositoryPort);
    }

    @Bean
    public RestaurantService restaurantService(RestaurantRepositoryPort restaurantRepositoryPort,
                                               UserRepositoryPort userRepositoryPort) {
        return new RestaurantService(restaurantRepositoryPort, userRepositoryPort);
    }

    @Bean
    public MenuItemService menuItemService(MenuItemRepositoryPort menuItemRepositoryPort,
                                           RestaurantRepositoryPort restaurantRepositoryPort) {
        return new MenuItemService(menuItemRepositoryPort, restaurantRepositoryPort);
    }
}
