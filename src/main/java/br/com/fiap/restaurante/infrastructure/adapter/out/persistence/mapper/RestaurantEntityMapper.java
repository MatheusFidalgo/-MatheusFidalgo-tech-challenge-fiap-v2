package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper;

import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.Restaurant;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.AddressEmbeddable;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.RestaurantEntity;

public class RestaurantEntityMapper {

    public RestaurantEntity toEntity(Restaurant r) {
        RestaurantEntity e = new RestaurantEntity();
        e.setId(r.getId());
        e.setName(r.getName());
        e.setCuisineType(r.getCuisineType());
        e.setOpeningHours(r.getOpeningHours());
        e.setOwnerId(r.getOwnerId());
        e.setLastUpdatedAt(r.getLastUpdatedAt());
        e.setAddress(toEmbeddable(r.getAddress()));
        return e;
    }

    public Restaurant toDomain(RestaurantEntity e) {
        return new Restaurant(
                e.getId(),
                e.getName(),
                toDomain(e.getAddress()),
                e.getCuisineType(),
                e.getOpeningHours(),
                e.getOwnerId(),
                e.getLastUpdatedAt()
        );
    }

    private AddressEmbeddable toEmbeddable(Address a) {
        if (a == null) return null;
        return new AddressEmbeddable(
                a.getStreet(), a.getNumber(), a.getComplement(),
                a.getCity(), a.getState(), a.getZipCode()
        );
    }

    private Address toDomain(AddressEmbeddable e) {
        if (e == null) return null;
        return new Address(
                e.getStreet(), e.getNumber(), e.getComplement(),
                e.getCity(), e.getState(), e.getZipCode()
        );
    }
}
