package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository;

import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataMenuItemRepository extends JpaRepository<MenuItemEntity, UUID> {
    List<MenuItemEntity> findByRestaurantId(UUID restaurantId);
}
