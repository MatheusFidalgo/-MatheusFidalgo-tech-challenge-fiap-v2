package br.com.fiap.restaurante.infrastructure.adapter.out.persistence;

import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.out.UserTypeRepositoryPort;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.UserTypeEntityMapper;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository.SpringDataUserTypeRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UserTypePersistenceAdapter implements UserTypeRepositoryPort {

    private final SpringDataUserTypeRepository repository;
    private final UserTypeEntityMapper mapper;

    public UserTypePersistenceAdapter(SpringDataUserTypeRepository repository,
                                      UserTypeEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public UserType save(UserType userType) {
        return mapper.toDomain(repository.save(mapper.toEntity(userType)));
    }

    @Override
    public Optional<UserType> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UserType> findByNameIgnoreCase(String name) {
        return repository.findByNameIgnoreCase(name).map(mapper::toDomain);
    }

    @Override
    public List<UserType> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return repository.existsByNameIgnoreCase(name);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
