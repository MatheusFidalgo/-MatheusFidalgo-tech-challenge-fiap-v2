package br.com.fiap.restaurante.infrastructure.adapter.out.persistence;

import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.domain.port.out.UserRepositoryPort;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.UserEntity;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.UserEntityMapper;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository.SpringDataUserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter que implementa o port de saida usando Spring Data JPA.
 * Toda a tecnologia de persistencia fica isolada aqui.
 */
@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository repository;
    private final UserEntityMapper mapper;

    public UserPersistenceAdapter(SpringDataUserRepository repository, UserEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        UserEntity saved = repository.save(mapper.toEntity(user));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmailIgnoreCase(email).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return repository.findByLogin(login).map(mapper::toDomain);
    }

    @Override
    public List<User> findByNameContainingIgnoreCase(String name) {
        return repository.findByNameContainingIgnoreCase(name).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<User> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmailIgnoreCase(email);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
