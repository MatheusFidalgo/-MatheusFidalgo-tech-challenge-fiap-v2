package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.MenuItemNotFoundException;
import br.com.fiap.restaurante.domain.exception.RestaurantNotFoundException;
import br.com.fiap.restaurante.domain.model.MenuItem;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.domain.port.out.MenuItemRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.RestaurantRepositoryPort;

import java.util.List;
import java.util.UUID;

/**
 * Use cases de CRUD de itens do cardapio. Valida que o restaurante existe.
 */
public class MenuItemService implements
        CreateMenuItemUseCase,
        UpdateMenuItemUseCase,
        DeleteMenuItemUseCase,
        FindMenuItemUseCase {

    private final MenuItemRepositoryPort repository;
    private final RestaurantRepositoryPort restaurantRepository;

    public MenuItemService(MenuItemRepositoryPort repository,
                           RestaurantRepositoryPort restaurantRepository) {
        this.repository = repository;
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public MenuItem create(CreateMenuItemCommand cmd) {
        requireRestaurantExists(cmd.restaurantId());
        MenuItem item = MenuItem.create(cmd.restaurantId(), cmd.name(), cmd.description(),
                cmd.price(), cmd.availableOnlyAtRestaurant(), cmd.photoPath());
        return repository.save(item);
    }

    @Override
    public MenuItem update(UpdateMenuItemCommand cmd) {
        MenuItem item = repository.findById(cmd.id())
                .orElseThrow(() -> new MenuItemNotFoundException(cmd.id()));
        item.updateInfo(cmd.name(), cmd.description(), cmd.price(),
                cmd.availableOnlyAtRestaurant(), cmd.photoPath());
        return repository.save(item);
    }

    @Override
    public void delete(UUID id) {
        if (repository.findById(id).isEmpty()) {
            throw new MenuItemNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Override
    public MenuItem findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new MenuItemNotFoundException(id));
    }

    @Override
    public List<MenuItem> findByRestaurant(UUID restaurantId) {
        requireRestaurantExists(restaurantId);
        return repository.findByRestaurantId(restaurantId);
    }

    @Override
    public List<MenuItem> findAll() {
        return repository.findAll();
    }

    private void requireRestaurantExists(UUID restaurantId) {
        if (restaurantRepository.findById(restaurantId).isEmpty()) {
            throw new RestaurantNotFoundException(restaurantId);
        }
    }
}
