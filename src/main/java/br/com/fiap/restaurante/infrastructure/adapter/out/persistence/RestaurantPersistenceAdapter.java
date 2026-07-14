package br.com.fiap.restaurante.infrastructure.adapter.out.persistence;

import br.com.fiap.restaurante.domain.model.Restaurant;
import br.com.fiap.restaurante.domain.port.out.RestaurantRepositoryPort;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.RestaurantEntityMapper;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository.SpringDataRestaurantRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RestaurantPersistenceAdapter implements RestaurantRepositoryPort {

    private final SpringDataRestaurantRepository repository;
    private final RestaurantEntityMapper mapper;

    public RestaurantPersistenceAdapter(SpringDataRestaurantRepository repository,
                                        RestaurantEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        return mapper.toDomain(repository.save(mapper.toEntity(restaurant)));
    }

    @Override
    public Optional<Restaurant> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Restaurant> findByNameContainingIgnoreCase(String name) {
        return repository.findByNameContainingIgnoreCase(name).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Restaurant> findByOwnerId(UUID ownerId) {
        return repository.findByOwnerId(ownerId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Restaurant> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
