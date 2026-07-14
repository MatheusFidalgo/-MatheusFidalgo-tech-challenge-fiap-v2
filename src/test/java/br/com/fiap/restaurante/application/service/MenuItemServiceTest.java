package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.MenuItemNotFoundException;
import br.com.fiap.restaurante.domain.exception.RestaurantNotFoundException;
import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.MenuItem;
import br.com.fiap.restaurante.domain.model.Restaurant;
import br.com.fiap.restaurante.domain.port.in.CreateMenuItemCommand;
import br.com.fiap.restaurante.domain.port.in.UpdateMenuItemCommand;
import br.com.fiap.restaurante.domain.port.out.MenuItemRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.RestaurantRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuItemServiceTest {

    @Mock MenuItemRepositoryPort repository;
    @Mock RestaurantRepositoryPort restaurantRepository;

    MenuItemService service;

    @BeforeEach
    void setup() {
        service = new MenuItemService(repository, restaurantRepository);
    }

    private Restaurant restaurant(UUID id) {
        Restaurant r = Restaurant.create("Cantina",
                new Address("R", "1", null, "SP", "SP", "01000-000"), "Italiana", "11h", UUID.randomUUID());
        r.setId(id);
        return r;
    }

    @Test
    void create_salvaQuandoRestauranteExiste() {
        UUID rest = UUID.randomUUID();
        when(restaurantRepository.findById(rest)).thenReturn(Optional.of(restaurant(rest)));
        when(repository.save(any())).thenAnswer(i -> {
            MenuItem m = i.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        MenuItem m = service.create(new CreateMenuItemCommand(rest, "Lasanha", "Massa",
                new BigDecimal("49.90"), true, "/f.jpg"));
        assertThat(m.getId()).isNotNull();
        assertThat(m.isAvailableOnlyAtRestaurant()).isTrue();
    }

    @Test
    void create_lancaQuandoRestauranteNaoExiste() {
        UUID rest = UUID.randomUUID();
        when(restaurantRepository.findById(rest)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(new CreateMenuItemCommand(rest, "X", "Y",
                BigDecimal.ONE, false, null))).isInstanceOf(RestaurantNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void update_atualizaQuandoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(
                MenuItem.create(UUID.randomUUID(), "Lasanha", "Massa", BigDecimal.TEN, true, null)));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        MenuItem m = service.update(new UpdateMenuItemCommand(id, "Nhoque", "Batata",
                new BigDecimal("39.90"), false, "/n.jpg"));
        assertThat(m.getName()).isEqualTo("Nhoque");
        assertThat(m.isAvailableOnlyAtRestaurant()).isFalse();
    }

    @Test
    void update_lancaQuandoNaoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(new UpdateMenuItemCommand(id, "X", "Y",
                BigDecimal.ONE, false, null))).isInstanceOf(MenuItemNotFoundException.class);
    }

    @Test
    void delete_removeQuandoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(
                MenuItem.create(UUID.randomUUID(), "L", "M", BigDecimal.TEN, true, null)));
        service.delete(id);
        verify(repository).deleteById(id);
    }

    @Test
    void delete_lancaQuandoNaoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(MenuItemNotFoundException.class);
    }

    @Test
    void findById_retornaOuLanca() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(
                MenuItem.create(UUID.randomUUID(), "L", "M", BigDecimal.TEN, true, null)));
        assertThat(service.findById(id).getName()).isEqualTo("L");

        UUID other = UUID.randomUUID();
        when(repository.findById(other)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(other)).isInstanceOf(MenuItemNotFoundException.class);
    }

    @Test
    void findByRestaurant_validaRestauranteEDelegaBusca() {
        UUID rest = UUID.randomUUID();
        when(restaurantRepository.findById(rest)).thenReturn(Optional.of(restaurant(rest)));
        when(repository.findByRestaurantId(rest)).thenReturn(List.of());
        assertThat(service.findByRestaurant(rest)).isEmpty();
    }

    @Test
    void findByRestaurant_lancaQuandoRestauranteNaoExiste() {
        UUID rest = UUID.randomUUID();
        when(restaurantRepository.findById(rest)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findByRestaurant(rest))
                .isInstanceOf(RestaurantNotFoundException.class);
    }

    @Test
    void findAll_delega() {
        when(repository.findAll()).thenReturn(List.of());
        assertThat(service.findAll()).isEmpty();
    }
}
