package br.com.fiap.restaurante.infrastructure.adapter.out.persistence;

import br.com.fiap.restaurante.domain.model.MenuItem;
import br.com.fiap.restaurante.domain.port.out.MenuItemRepositoryPort;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.mapper.MenuItemEntityMapper;
import br.com.fiap.restaurante.infrastructure.adapter.out.persistence.repository.SpringDataMenuItemRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MenuItemPersistenceAdapter implements MenuItemRepositoryPort {

    private final SpringDataMenuItemRepository repository;
    private final MenuItemEntityMapper mapper;

    public MenuItemPersistenceAdapter(SpringDataMenuItemRepository repository,
                                      MenuItemEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public MenuItem save(MenuItem menuItem) {
        return mapper.toDomain(repository.save(mapper.toEntity(menuItem)));
    }

    @Override
    public Optional<MenuItem> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<MenuItem> findByRestaurantId(UUID restaurantId) {
        return repository.findByRestaurantId(restaurantId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<MenuItem> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
