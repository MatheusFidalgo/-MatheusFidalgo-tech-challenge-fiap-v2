package br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper;

import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.CreateUserTypeCommand;
import br.com.fiap.restaurante.domain.port.in.UpdateUserTypeCommand;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.CreateUserTypeRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.UpdateUserTypeRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.UserTypeResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserTypeDtoMapper {

    public CreateUserTypeCommand toCommand(CreateUserTypeRequest req) {
        return new CreateUserTypeCommand(req.name());
    }

    public UpdateUserTypeCommand toCommand(UUID id, UpdateUserTypeRequest req) {
        return new UpdateUserTypeCommand(id, req.name());
    }

    public UserTypeResponse toResponse(UserType type) {
        return new UserTypeResponse(type.getId(), type.getName());
    }
}
