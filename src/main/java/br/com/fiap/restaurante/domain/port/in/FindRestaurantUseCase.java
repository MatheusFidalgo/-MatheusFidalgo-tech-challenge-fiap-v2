package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.Restaurant;

import java.util.List;
import java.util.UUID;

public interface FindRestaurantUseCase {
    Restaurant findById(UUID id);
    List<Restaurant> findByName(String name);
    List<Restaurant> findByOwner(UUID ownerId);
    List<Restaurant> findAll();
}
