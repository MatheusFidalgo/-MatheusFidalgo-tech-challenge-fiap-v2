package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.MenuItem;

import java.util.List;
import java.util.UUID;

public interface FindMenuItemUseCase {
    MenuItem findById(UUID id);
    List<MenuItem> findByRestaurant(UUID restaurantId);
    List<MenuItem> findAll();
}
