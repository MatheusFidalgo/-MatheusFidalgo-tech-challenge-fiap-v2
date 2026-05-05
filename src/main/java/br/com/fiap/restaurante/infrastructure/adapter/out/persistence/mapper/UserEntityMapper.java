package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper;

import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.AddressEmbeddable;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.UserEntity;

/**
 * Converte entre dominio (User/Address) e entidade JPA (UserEntity/AddressEmbeddable).
 * Mantem o dominio livre de anotacoes ORM.
 */
public class UserEntityMapper {

    public UserEntity toEntity(User user) {
        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setName(user.getName());
        entity.setEmail(user.getEmail());
        entity.setLogin(user.getLogin());
        entity.setPassword(user.getPassword());
        entity.setLastUpdatedAt(user.getLastUpdatedAt());
        entity.setType(user.getType());
        entity.setAddress(toEmbeddable(user.getAddress()));
        return entity;
    }

    public User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getLogin(),
                entity.getPassword(),
                entity.getLastUpdatedAt(),
                toDomain(entity.getAddress()),
                entity.getType()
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
