package br.com.fiap.restaurante.domain.port.out;

import br.com.fiap.restaurante.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de saida (output port). O dominio define o contrato; o adapter de persistencia
 * implementa. Permite trocar a tecnologia de banco sem afetar o dominio.
 */
public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    Optional<User> findByLogin(String login);

    List<User> findByNameContainingIgnoreCase(String name);

    List<User> findAll();

    boolean existsByEmail(String email);

    void deleteById(UUID id);
}
