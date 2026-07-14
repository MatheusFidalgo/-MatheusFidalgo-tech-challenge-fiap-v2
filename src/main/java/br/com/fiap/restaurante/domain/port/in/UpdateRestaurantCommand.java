package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.Address;

import java.util.UUID;

public record UpdateRestaurantCommand(
        UUID id,
        String name,
        Address address,
        String cuisineType,
        String openingHours,
        UUID ownerId
) { }
