package br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper;

import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.CreateUserCommand;
import br.com.fiap.restaurante.domain.port.in.UpdateUserCommand;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.*;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserDtoMapper {

    public CreateUserCommand toCommand(CreateUserRequest req) {
        return new CreateUserCommand(
                req.name(), req.email(), req.login(), req.password(),
                toDomain(req.address()), req.userTypeId()
        );
    }

    public UpdateUserCommand toCommand(UUID id, UpdateUserRequest req) {
        return new UpdateUserCommand(
                id, req.name(), req.email(), req.login(),
                toDomain(req.address())
        );
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getLogin(),
                toTypeResponse(user.getType()),
                user.getLastUpdatedAt(),
                toDto(user.getAddress())
        );
    }

    private UserTypeResponse toTypeResponse(UserType type) {
        if (type == null) return null;
        return new UserTypeResponse(type.getId(), type.getName());
    }

    private Address toDomain(AddressDto dto) {
        if (dto == null) return null;
        return new Address(
                dto.street(), dto.number(), dto.complement(),
                dto.city(), dto.state(), dto.zipCode()
        );
    }

    private AddressDto toDto(Address a) {
        if (a == null) return null;
        return new AddressDto(
                a.getStreet(), a.getNumber(), a.getComplement(),
                a.getCity(), a.getState(), a.getZipCode()
        );
    }
}
