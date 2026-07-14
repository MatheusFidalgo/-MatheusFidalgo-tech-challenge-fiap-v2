package br.com.fiap.restaurante.domain.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateMenuItemCommand(
        UUID restaurantId,
        String name,
        String description,
        BigDecimal price,
        boolean availableOnlyAtRestaurant,
        String photoPath
) { }
