package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper;

import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity.UserTypeEntity;

public class UserTypeEntityMapper {

    public UserTypeEntity toEntity(UserType type) {
        return new UserTypeEntity(type.getId(), type.getName());
    }

    public UserType toDomain(UserTypeEntity entity) {
        return new UserType(entity.getId(), entity.getName());
    }
}
