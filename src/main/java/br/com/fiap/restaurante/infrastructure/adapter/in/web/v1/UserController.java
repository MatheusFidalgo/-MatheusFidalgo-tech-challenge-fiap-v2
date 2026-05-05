package br.com.fiap.restaurante.infrastructure.adapter.in.web.v1;

import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.*;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper.UserDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@RequestMapping("/api/v1/users")
@Tag(name = "Usuarios", description = "Operacoes de cadastro, atualizacao, busca e exclusao de usuarios")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final FindUserUseCase findUserUseCase;
    private final UserDtoMapper mapper;

    public UserController(CreateUserUseCase createUserUseCase,
                          UpdateUserUseCase updateUserUseCase,
                          DeleteUserUseCase deleteUserUseCase,
                          ChangePasswordUseCase changePasswordUseCase,
                          FindUserUseCase findUserUseCase,
                          UserDtoMapper mapper) {
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.findUserUseCase = findUserUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastra um novo usuario (cliente ou dono de restaurante)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario criado",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos",
                    content = @Content(examples = @ExampleObject(value = """
                            { "type": "about:blank", "title": "Erro de validacao",
                              "status": 400, "detail": "Existem campos invalidos",
                              "errors": [ { "field": "email", "message": "must be a well-formed email address" } ] }"""))),
            @ApiResponse(responseCode = "409", description = "E-mail ja cadastrado",
                    content = @Content(examples = @ExampleObject(value = """
                            { "type": "about:blank", "title": "Conflito",
                              "status": 409, "detail": "E-mail ja cadastrado: maria@email.com" }""")))
    })
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request,
                                               UriComponentsBuilder uriBuilder) {
        User created = createUserUseCase.create(mapper.toCommand(request));
        URI location = uriBuilder.path("/api/v1/users/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @Operation(summary = "Atualiza dados do usuario (NAO altera senha)")
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        User updated = updateUserUseCase.update(mapper.toCommand(id, request));
        return mapper.toResponse(updated);
    }

    @Operation(summary = "Troca a senha do usuario (endpoint exclusivo)")
    @PatchMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@PathVariable UUID id, @Valid @RequestBody ChangePasswordRequest request) {
        changePasswordUseCase.changePassword(
                new ChangePasswordCommand(id, request.currentPassword(), request.newPassword())
        );
    }

    @Operation(summary = "Exclui um usuario")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteUserUseCase.delete(id);
    }

    @Operation(summary = "Busca usuario por ID")
    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable UUID id) {
        return mapper.toResponse(findUserUseCase.findById(id));
    }

    @Operation(summary = "Lista usuarios. Filtro opcional por nome (case-insensitive, contains)")
    @GetMapping
    public List<UserResponse> list(@RequestParam(required = false) String name) {
        List<User> users = (name == null || name.isBlank())
                ? findUserUseCase.findAll()
                : findUserUseCase.findByName(name);
        return users.stream().map(mapper::toResponse).toList();
    }
}
