package br.com.fiap.restaurante.infrastructure.adapter.in.web.v1;

import br.com.fiap.restaurante.domain.model.Restaurant;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.CreateRestaurantRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.RestaurantResponse;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.UpdateRestaurantRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper.RestaurantDtoMapper;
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
@RequestMapping("/api/v1/restaurants")
@Tag(name = "Restaurantes", description = "CRUD de restaurantes")
public class RestaurantController {

    private final CreateRestaurantUseCase createUseCase;
    private final UpdateRestaurantUseCase updateUseCase;
    private final DeleteRestaurantUseCase deleteUseCase;
    private final FindRestaurantUseCase findUseCase;
    private final RestaurantDtoMapper mapper;

    public RestaurantController(CreateRestaurantUseCase createUseCase,
                                UpdateRestaurantUseCase updateUseCase,
                                DeleteRestaurantUseCase deleteUseCase,
                                FindRestaurantUseCase findUseCase,
                                RestaurantDtoMapper mapper) {
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.deleteUseCase = deleteUseCase;
        this.findUseCase = findUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastra um novo restaurante (informe o id do usuario dono)")
    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Valid @RequestBody CreateRestaurantRequest request,
                                                      UriComponentsBuilder uriBuilder) {
        Restaurant created = createUseCase.create(mapper.toCommand(request));
        URI location = uriBuilder.path("/api/v1/restaurants/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @Operation(summary = "Atualiza um restaurante")
    @PutMapping("/{id}")
    public RestaurantResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateRestaurantRequest request) {
        return mapper.toResponse(updateUseCase.update(mapper.toCommand(id, request)));
    }

    @Operation(summary = "Exclui um restaurante")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteUseCase.delete(id);
    }

    @Operation(summary = "Busca restaurante por ID")
    @GetMapping("/{id}")
    public RestaurantResponse findById(@PathVariable UUID id) {
        return mapper.toResponse(findUseCase.findById(id));
    }

    @Operation(summary = "Lista restaurantes. Filtros opcionais por nome ou por dono (ownerId)")
    @GetMapping
    public List<RestaurantResponse> list(@RequestParam(required = false) String name,
                                         @RequestParam(required = false) UUID ownerId) {
        List<Restaurant> result;
        if (ownerId != null) {
            result = findUseCase.findByOwner(ownerId);
        } else if (name != null && !name.isBlank()) {
            result = findUseCase.findByName(name);
        } else {
            result = findUseCase.findAll();
        }
        return result.stream().map(mapper::toResponse).toList();
    }
}
