package br.com.fiap.restaurante.domain.port.out;

import br.com.fiap.restaurante.domain.model.Restaurant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepositoryPort {

    Restaurant save(Restaurant restaurant);

    Optional<Restaurant> findById(UUID id);

    List<Restaurant> findByNameContainingIgnoreCase(String name);

    List<Restaurant> findByOwnerId(UUID ownerId);

    List<Restaurant> findAll();

    void deleteById(UUID id);
}
