package br.com.fiap.restaurante.domain.port.out;

import br.com.fiap.restaurante.domain.model.MenuItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuItemRepositoryPort {

    MenuItem save(MenuItem menuItem);

    Optional<MenuItem> findById(UUID id);

    List<MenuItem> findByRestaurantId(UUID restaurantId);

    List<MenuItem> findAll();

    void deleteById(UUID id);
}
