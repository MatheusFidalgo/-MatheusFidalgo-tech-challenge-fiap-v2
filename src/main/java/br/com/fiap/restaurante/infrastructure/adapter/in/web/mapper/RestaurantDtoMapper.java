package br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper;

import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.Restaurant;
import br.com.fiap.restaurante.domain.port.in.CreateRestaurantCommand;
import br.com.fiap.restaurante.domain.port.in.UpdateRestaurantCommand;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.*;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RestaurantDtoMapper {

    public CreateRestaurantCommand toCommand(CreateRestaurantRequest req) {
        return new CreateRestaurantCommand(
                req.name(), toDomain(req.address()), req.cuisineType(),
                req.openingHours(), req.ownerId()
        );
    }

    public UpdateRestaurantCommand toCommand(UUID id, UpdateRestaurantRequest req) {
        return new UpdateRestaurantCommand(
                id, req.name(), toDomain(req.address()), req.cuisineType(),
                req.openingHours(), req.ownerId()
        );
    }

    public RestaurantResponse toResponse(Restaurant r) {
        return new RestaurantResponse(
                r.getId(), r.getName(), toDto(r.getAddress()), r.getCuisineType(),
                r.getOpeningHours(), r.getOwnerId(), r.getLastUpdatedAt()
        );
    }

    private Address toDomain(AddressDto dto) {
        if (dto == null) return null;
        return new Address(dto.street(), dto.number(), dto.complement(),
                dto.city(), dto.state(), dto.zipCode());
    }

    private AddressDto toDto(Address a) {
        if (a == null) return null;
        return new AddressDto(a.getStreet(), a.getNumber(), a.getComplement(),
                a.getCity(), a.getState(), a.getZipCode());
    }
}
