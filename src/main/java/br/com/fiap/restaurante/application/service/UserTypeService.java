package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.UserTypeAlreadyExistsException;
import br.com.fiap.restaurante.domain.exception.UserTypeNotFoundException;
import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.domain.port.out.UserTypeRepositoryPort;

import java.util.List;
import java.util.UUID;

/**
 * Use cases de CRUD de Tipo de Usuario. POJO da camada de aplicacao.
 */
public class UserTypeService implements
        CreateUserTypeUseCase,
        UpdateUserTypeUseCase,
        DeleteUserTypeUseCase,
        FindUserTypeUseCase {

    private final UserTypeRepositoryPort repository;

    public UserTypeService(UserTypeRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public UserType create(CreateUserTypeCommand cmd) {
        if (repository.existsByNameIgnoreCase(cmd.name())) {
            throw new UserTypeAlreadyExistsException(cmd.name());
        }
        return repository.save(UserType.of(cmd.name()));
    }

    @Override
    public UserType update(UpdateUserTypeCommand cmd) {
        UserType type = repository.findById(cmd.id())
                .orElseThrow(() -> new UserTypeNotFoundException(cmd.id()));

        if (!type.getName().equalsIgnoreCase(cmd.name())
                && repository.existsByNameIgnoreCase(cmd.name())) {
            throw new UserTypeAlreadyExistsException(cmd.name());
        }

        type.rename(cmd.name());
        return repository.save(type);
    }

    @Override
    public void delete(UUID id) {
        if (repository.findById(id).isEmpty()) {
            throw new UserTypeNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Override
    public UserType findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new UserTypeNotFoundException(id));
    }

    @Override
    public List<UserType> findAll() {
        return repository.findAll();
    }
}
