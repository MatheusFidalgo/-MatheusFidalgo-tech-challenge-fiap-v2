package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.RestaurantNotFoundException;
import br.com.fiap.restaurante.domain.exception.UserNotFoundException;
import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.Restaurant;
import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.CreateRestaurantCommand;
import br.com.fiap.restaurante.domain.port.in.UpdateRestaurantCommand;
import br.com.fiap.restaurante.domain.port.out.RestaurantRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock RestaurantRepositoryPort repository;
    @Mock UserRepositoryPort userRepository;

    RestaurantService service;

    Address addr = new Address("Rua A", "1", null, "SP", "SP", "01000-000");

    @BeforeEach
    void setup() {
        service = new RestaurantService(repository, userRepository);
    }

    private User owner(UUID id) {
        return new User(id, "Dono", "d@e.com", "dono", "hash",
                java.time.LocalDateTime.now(), addr, new UserType(UUID.randomUUID(), "Dono"));
    }

    @Test
    void create_salvaQuandoDonoExiste() {
        UUID owner = UUID.randomUUID();
        when(userRepository.findById(owner)).thenReturn(Optional.of(owner(owner)));
        when(repository.save(any())).thenAnswer(i -> {
            Restaurant r = i.getArgument(0);
            r.setId(UUID.randomUUID());
            return r;
        });

        Restaurant r = service.create(new CreateRestaurantCommand("Cantina", addr, "Italiana", "11-23h", owner));
        assertThat(r.getId()).isNotNull();
        assertThat(r.getOwnerId()).isEqualTo(owner);
    }

    @Test
    void create_lancaQuandoDonoNaoExiste() {
        UUID owner = UUID.randomUUID();
        when(userRepository.findById(owner)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(
                new CreateRestaurantCommand("Cantina", addr, "Italiana", "11-23h", owner)))
                .isInstanceOf(UserNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void update_atualizaQuandoTudoValido() {
        UUID id = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(
                Restaurant.create("Cantina", addr, "Italiana", "11-23h", owner)));
        when(userRepository.findById(owner)).thenReturn(Optional.of(owner(owner)));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        Restaurant r = service.update(new UpdateRestaurantCommand(id, "Trattoria", addr, "Med", "12h", owner));
        assertThat(r.getName()).isEqualTo("Trattoria");
    }

    @Test
    void update_lancaQuandoRestauranteNaoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(
                new UpdateRestaurantCommand(id, "T", addr, "M", "12h", UUID.randomUUID())))
                .isInstanceOf(RestaurantNotFoundException.class);
    }

    @Test
    void update_lancaQuandoNovoDonoNaoExiste() {
        UUID id = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(
                Restaurant.create("Cantina", addr, "Italiana", "11-23h", owner)));
        when(userRepository.findById(owner)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(
                new UpdateRestaurantCommand(id, "T", addr, "M", "12h", owner)))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void delete_removeQuandoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(
                Restaurant.create("Cantina", addr, "Italiana", "11-23h", UUID.randomUUID())));
        service.delete(id);
        verify(repository).deleteById(id);
    }

    @Test
    void delete_lancaQuandoNaoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(RestaurantNotFoundException.class);
    }

    @Test
    void findById_retornaOuLanca() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(
                Restaurant.create("Cantina", addr, "Italiana", "11-23h", UUID.randomUUID())));
        assertThat(service.findById(id).getName()).isEqualTo("Cantina");

        UUID other = UUID.randomUUID();
        when(repository.findById(other)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(other)).isInstanceOf(RestaurantNotFoundException.class);
    }

    @Test
    void buscas_delegamAoRepositorio() {
        when(repository.findByNameContainingIgnoreCase("can")).thenReturn(List.of());
        when(repository.findByOwnerId(any())).thenReturn(List.of());
        when(repository.findAll()).thenReturn(List.of());
        assertThat(service.findByName("can")).isEmpty();
        assertThat(service.findByOwner(UUID.randomUUID())).isEmpty();
        assertThat(service.findAll()).isEmpty();
    }
}
