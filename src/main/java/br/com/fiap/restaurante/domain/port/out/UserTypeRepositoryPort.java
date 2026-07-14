package br.com.fiap.restaurante.domain.port.out;

import br.com.fiap.restaurante.domain.model.UserType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de saida para persistencia de tipos de usuario.
 */
public interface UserTypeRepositoryPort {

    UserType save(UserType userType);

    Optional<UserType> findById(UUID id);

    Optional<UserType> findByNameIgnoreCase(String name);

    List<UserType> findAll();

    boolean existsByNameIgnoreCase(String name);

    void deleteById(UUID id);
}
