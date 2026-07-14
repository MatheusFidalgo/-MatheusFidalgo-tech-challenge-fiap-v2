package br.com.fiap.restaurante.infrastructure.adapter.in.web.v1;

import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.CreateUserTypeRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.UpdateUserTypeRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.UserTypeResponse;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper.UserTypeDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/user-types")
@Tag(name = "Tipos de Usuario", description = "CRUD de tipos de usuario (ex: Cliente, Dono de Restaurante)")
public class UserTypeController {

    private final CreateUserTypeUseCase createUseCase;
    private final UpdateUserTypeUseCase updateUseCase;
    private final DeleteUserTypeUseCase deleteUseCase;
    private final FindUserTypeUseCase findUseCase;
    private final UserTypeDtoMapper mapper;

    public UserTypeController(CreateUserTypeUseCase createUseCase,
                             UpdateUserTypeUseCase updateUseCase,
                             DeleteUserTypeUseCase deleteUseCase,
                             FindUserTypeUseCase findUseCase,
                             UserTypeDtoMapper mapper) {
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.deleteUseCase = deleteUseCase;
        this.findUseCase = findUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastra um novo tipo de usuario")
    @PostMapping
    public ResponseEntity<UserTypeResponse> create(@Valid @RequestBody CreateUserTypeRequest request,
                                                    UriComponentsBuilder uriBuilder) {
        UserType created = createUseCase.create(mapper.toCommand(request));
        URI location = uriBuilder.path("/api/v1/user-types/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @Operation(summary = "Atualiza o nome de um tipo de usuario")
    @PutMapping("/{id}")
    public UserTypeResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateUserTypeRequest request) {
        return mapper.toResponse(updateUseCase.update(mapper.toCommand(id, request)));
    }

    @Operation(summary = "Exclui um tipo de usuario")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteUseCase.delete(id);
    }

    @Operation(summary = "Busca tipo de usuario por ID")
    @GetMapping("/{id}")
    public UserTypeResponse findById(@PathVariable UUID id) {
        return mapper.toResponse(findUseCase.findById(id));
    }

    @Operation(summary = "Lista todos os tipos de usuario")
    @GetMapping
    public List<UserTypeResponse> list() {
        return findUseCase.findAll().stream().map(mapper::toResponse).toList();
    }
}
