package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.UserTypeAlreadyExistsException;
import br.com.fiap.restaurante.domain.exception.UserTypeNotFoundException;
import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.CreateUserTypeCommand;
import br.com.fiap.restaurante.domain.port.in.UpdateUserTypeCommand;
import br.com.fiap.restaurante.domain.port.out.UserTypeRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserTypeServiceTest {

    @Mock
    UserTypeRepositoryPort repository;

    UserTypeService service;

    @BeforeEach
    void setup() {
        service = new UserTypeService(repository);
    }

    @Test
    void create_salvaQuandoNomeNaoExiste() {
        when(repository.existsByNameIgnoreCase("Cliente")).thenReturn(false);
        when(repository.save(any())).thenAnswer(i -> {
            UserType t = i.getArgument(0);
            return new UserType(UUID.randomUUID(), t.getName());
        });

        UserType result = service.create(new CreateUserTypeCommand("Cliente"));

        assertThat(result.getId()).isNotNull();
        assertThat(result.getName()).isEqualTo("Cliente");
        ArgumentCaptor<UserType> captor = ArgumentCaptor.forClass(UserType.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Cliente");
    }

    @Test
    void create_lancaQuandoNomeDuplicado() {
        when(repository.existsByNameIgnoreCase("Cliente")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new CreateUserTypeCommand("Cliente")))
                .isInstanceOf(UserTypeAlreadyExistsException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void update_renomeiaComSucesso() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new UserType(id, "Cliente")));
        when(repository.existsByNameIgnoreCase("Consumidor")).thenReturn(false);
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        UserType result = service.update(new UpdateUserTypeCommand(id, "Consumidor"));
        assertThat(result.getName()).isEqualTo("Consumidor");
    }

    @Test
    void update_mesmoNomeNaoChecaDuplicidade() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new UserType(id, "Cliente")));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.update(new UpdateUserTypeCommand(id, "cliente"));
        verify(repository, never()).existsByNameIgnoreCase(any());
    }

    @Test
    void update_lancaQuandoNovoNomeJaExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new UserType(id, "Cliente")));
        when(repository.existsByNameIgnoreCase("Dono")).thenReturn(true);
        assertThatThrownBy(() -> service.update(new UpdateUserTypeCommand(id, "Dono")))
                .isInstanceOf(UserTypeAlreadyExistsException.class);
    }

    @Test
    void update_lancaQuandoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(new UpdateUserTypeCommand(id, "X")))
                .isInstanceOf(UserTypeNotFoundException.class);
    }

    @Test
    void delete_removeQuandoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new UserType(id, "Cliente")));
        service.delete(id);
        verify(repository).deleteById(id);
    }

    @Test
    void delete_lancaQuandoNaoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(UserTypeNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void findById_retornaOuLanca() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new UserType(id, "Cliente")));
        assertThat(service.findById(id).getName()).isEqualTo("Cliente");

        UUID other = UUID.randomUUID();
        when(repository.findById(other)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(other)).isInstanceOf(UserTypeNotFoundException.class);
    }

    @Test
    void findAll_delegaAoRepositorio() {
        when(repository.findAll()).thenReturn(List.of(new UserType(UUID.randomUUID(), "Cliente")));
        assertThat(service.findAll()).hasSize(1);
    }
}
