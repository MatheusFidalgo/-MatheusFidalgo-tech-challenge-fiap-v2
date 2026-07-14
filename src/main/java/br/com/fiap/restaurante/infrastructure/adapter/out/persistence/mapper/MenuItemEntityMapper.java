package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper;

import br.com.fiap.restaurante.domain.model.MenuItem;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.MenuItemEntity;

public class MenuItemEntityMapper {

    public MenuItemEntity toEntity(MenuItem m) {
        MenuItemEntity e = new MenuItemEntity();
        e.setId(m.getId());
        e.setRestaurantId(m.getRestaurantId());
        e.setName(m.getName());
        e.setDescription(m.getDescription());
        e.setPrice(m.getPrice());
        e.setAvailableOnlyAtRestaurant(m.isAvailableOnlyAtRestaurant());
        e.setPhotoPath(m.getPhotoPath());
        e.setLastUpdatedAt(m.getLastUpdatedAt());
        return e;
    }

    public MenuItem toDomain(MenuItemEntity e) {
        return new MenuItem(
                e.getId(), e.getRestaurantId(), e.getName(), e.getDescription(),
                e.getPrice(), e.isAvailableOnlyAtRestaurant(), e.getPhotoPath(),
                e.getLastUpdatedAt()
        );
    }
}
