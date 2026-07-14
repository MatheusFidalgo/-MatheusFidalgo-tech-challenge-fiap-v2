package br.com.fiap.restaurante.infrastructure.adapter.in.web.v1;

import br.com.fiap.restaurante.domain.model.MenuItem;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.CreateMenuItemRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.MenuItemResponse;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.UpdateMenuItemRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.mapper.MenuItemDtoMapper;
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
@RequestMapping("/api/v1/menu-items")
@Tag(name = "Itens do Cardapio", description = "CRUD de itens vendidos pelos restaurantes")
public class MenuItemController {

    private final CreateMenuItemUseCase createUseCase;
    private final UpdateMenuItemUseCase updateUseCase;
    private final DeleteMenuItemUseCase deleteUseCase;
    private final FindMenuItemUseCase findUseCase;
    private final MenuItemDtoMapper mapper;

    public MenuItemController(CreateMenuItemUseCase createUseCase,
                              UpdateMenuItemUseCase updateUseCase,
                              DeleteMenuItemUseCase deleteUseCase,
                              FindMenuItemUseCase findUseCase,
                              MenuItemDtoMapper mapper) {
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.deleteUseCase = deleteUseCase;
        this.findUseCase = findUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastra um novo item de cardapio (informe o id do restaurante)")
    @PostMapping
    public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody CreateMenuItemRequest request,
                                                    UriComponentsBuilder uriBuilder) {
        MenuItem created = createUseCase.create(mapper.toCommand(request));
        URI location = uriBuilder.path("/api/v1/menu-items/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @Operation(summary = "Atualiza um item de cardapio")
    @PutMapping("/{id}")
    public MenuItemResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateMenuItemRequest request) {
        return mapper.toResponse(updateUseCase.update(mapper.toCommand(id, request)));
    }

    @Operation(summary = "Exclui um item de cardapio")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteUseCase.delete(id);
    }

    @Operation(summary = "Busca item de cardapio por ID")
    @GetMapping("/{id}")
    public MenuItemResponse findById(@PathVariable UUID id) {
        return mapper.toResponse(findUseCase.findById(id));
    }

    @Operation(summary = "Lista itens de cardapio. Filtro opcional por restaurante (restaurantId)")
    @GetMapping
    public List<MenuItemResponse> list(@RequestParam(required = false) UUID restaurantId) {
        List<MenuItem> result = (restaurantId != null)
                ? findUseCase.findByRestaurant(restaurantId)
                : findUseCase.findAll();
        return result.stream().map(mapper::toResponse).toList();
    }
}
