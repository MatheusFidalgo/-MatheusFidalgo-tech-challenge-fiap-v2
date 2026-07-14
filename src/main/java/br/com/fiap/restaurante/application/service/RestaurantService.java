package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.RestaurantNotFoundException;
import br.com.fiap.restaurante.domain.exception.UserNotFoundException;
import br.com.fiap.restaurante.domain.model.Restaurant;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.domain.port.out.RestaurantRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.UserRepositoryPort;

import java.util.List;
import java.util.UUID;

/**
 * Use cases de CRUD de Restaurante. Valida que o dono (ownerId) e um usuario existente.
 */
public class RestaurantService implements
        CreateRestaurantUseCase,
        UpdateRestaurantUseCase,
        DeleteRestaurantUseCase,
        FindRestaurantUseCase {

    private final RestaurantRepositoryPort repository;
    private final UserRepositoryPort userRepository;

    public RestaurantService(RestaurantRepositoryPort repository,
                             UserRepositoryPort userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public Restaurant create(CreateRestaurantCommand cmd) {
        requireOwnerExists(cmd.ownerId());
        Restaurant restaurant = Restaurant.create(
                cmd.name(), cmd.address(), cmd.cuisineType(), cmd.openingHours(), cmd.ownerId());
        return repository.save(restaurant);
    }

    @Override
    public Restaurant update(UpdateRestaurantCommand cmd) {
        Restaurant restaurant = repository.findById(cmd.id())
                .orElseThrow(() -> new RestaurantNotFoundException(cmd.id()));
        requireOwnerExists(cmd.ownerId());

        restaurant.updateInfo(cmd.name(), cmd.address(), cmd.cuisineType(),
                cmd.openingHours(), cmd.ownerId());
        return repository.save(restaurant);
    }

    @Override
    public void delete(UUID id) {
        if (repository.findById(id).isEmpty()) {
            throw new RestaurantNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Override
    public Restaurant findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException(id));
    }

    @Override
    public List<Restaurant> findByName(String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public List<Restaurant> findByOwner(UUID ownerId) {
        return repository.findByOwnerId(ownerId);
    }

    @Override
    public List<Restaurant> findAll() {
        return repository.findAll();
    }

    private void requireOwnerExists(UUID ownerId) {
        if (userRepository.findById(ownerId).isEmpty()) {
            throw new UserNotFoundException(ownerId);
        }
    }
}
