package br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper;

import br.com.fiap.restaurante.domain.model.MenuItem;
import br.com.fiap.restaurante.domain.port.in.CreateMenuItemCommand;
import br.com.fiap.restaurante.domain.port.in.UpdateMenuItemCommand;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.CreateMenuItemRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.MenuItemResponse;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.UpdateMenuItemRequest;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MenuItemDtoMapper {

    public CreateMenuItemCommand toCommand(CreateMenuItemRequest req) {
        return new CreateMenuItemCommand(
                req.restaurantId(), req.name(), req.description(), req.price(),
                Boolean.TRUE.equals(req.availableOnlyAtRestaurant()), req.photoPath()
        );
    }

    public UpdateMenuItemCommand toCommand(UUID id, UpdateMenuItemRequest req) {
        return new UpdateMenuItemCommand(
                id, req.name(), req.description(), req.price(),
                Boolean.TRUE.equals(req.availableOnlyAtRestaurant()), req.photoPath()
        );
    }

    public MenuItemResponse toResponse(MenuItem m) {
        return new MenuItemResponse(
                m.getId(), m.getRestaurantId(), m.getName(), m.getDescription(),
                m.getPrice(), m.isAvailableOnlyAtRestaurant(), m.getPhotoPath(),
                m.getLastUpdatedAt()
        );
    }
}
