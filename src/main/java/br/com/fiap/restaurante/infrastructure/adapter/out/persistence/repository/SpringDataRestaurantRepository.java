package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository;

import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.RestaurantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataRestaurantRepository extends JpaRepository<RestaurantEntity, UUID> {
    List<RestaurantEntity> findByNameContainingIgnoreCase(String name);
    List<RestaurantEntity> findByOwnerId(UUID ownerId);
}
