package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.*;
import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.domain.port.out.PasswordEncoderPort;
import br.com.fiap.restaurante.domain.port.out.UserRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.UserTypeRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepositoryPort userRepository;
    @Mock UserTypeRepositoryPort userTypeRepository;
    @Mock PasswordEncoderPort passwordEncoder;

    UserService service;

    Address addr = new Address("Rua A", "1", null, "SP", "SP", "01000-000");
    UUID typeId = UUID.randomUUID();
    UserType type = new UserType(typeId, "Cliente");

    @BeforeEach
    void setup() {
        service = new UserService(userRepository, userTypeRepository, passwordEncoder);
    }

    private User existing(UUID id) {
        return new User(id, "Maria", "m@e.com", "maria", "hashed", LocalDateTime.now(), addr, type);
    }

    @Test
    void create_sucesso() {
        when(userRepository.existsByEmail("m@e.com")).thenReturn(false);
        when(userTypeRepository.findById(typeId)).thenReturn(Optional.of(type));
        when(passwordEncoder.encode("senha123")).thenReturn("hashed");
        when(userRepository.save(any())).thenAnswer(i -> {
            User u = i.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });

        User u = service.create(new CreateUserCommand("Maria", "m@e.com", "maria", "senha123", addr, typeId));
        assertThat(u.getId()).isNotNull();
        assertThat(u.getPassword()).isEqualTo("hashed");
        assertThat(u.getType()).isEqualTo(type);
    }

    @Test
    void create_lancaQuandoEmailExiste() {
        when(userRepository.existsByEmail("m@e.com")).thenReturn(true);
        assertThatThrownBy(() -> service.create(
                new CreateUserCommand("Maria", "m@e.com", "maria", "senha123", addr, typeId)))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void create_lancaQuandoSenhaFraca() {
        when(userRepository.existsByEmail("m@e.com")).thenReturn(false);
        assertThatThrownBy(() -> service.create(
                new CreateUserCommand("Maria", "m@e.com", "maria", "123", addr, typeId)))
                .isInstanceOf(InvalidPasswordException.class);
    }

    @Test
    void create_lancaQuandoTipoNaoExiste() {
        when(userRepository.existsByEmail("m@e.com")).thenReturn(false);
        when(userTypeRepository.findById(typeId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(
                new CreateUserCommand("Maria", "m@e.com", "maria", "senha123", addr, typeId)))
                .isInstanceOf(UserTypeNotFoundException.class);
    }

    @Test
    void update_sucesso() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        User u = service.update(new UpdateUserCommand(id, "Maria S", "m@e.com", "marias", addr));
        assertThat(u.getName()).isEqualTo("Maria S");
    }

    @Test
    void update_lancaQuandoNovoEmailJaExiste() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        when(userRepository.existsByEmail("novo@e.com")).thenReturn(true);
        assertThatThrownBy(() -> service.update(
                new UpdateUserCommand(id, "Maria", "novo@e.com", "maria", addr)))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void update_lancaQuandoUsuarioNaoExiste() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(
                new UpdateUserCommand(id, "Maria", "m@e.com", "maria", addr)))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void assignType_sucesso() {
        UUID id = UUID.randomUUID();
        UUID newTypeId = UUID.randomUUID();
        UserType newType = new UserType(newTypeId, "Dono de Restaurante");
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        when(userTypeRepository.findById(newTypeId)).thenReturn(Optional.of(newType));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        User u = service.assignType(id, newTypeId);
        assertThat(u.getType()).isEqualTo(newType);
    }

    @Test
    void assignType_lancaQuandoUsuarioNaoExiste() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.assignType(id, typeId))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void assignType_lancaQuandoTipoNaoExiste() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        when(userTypeRepository.findById(typeId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.assignType(id, typeId))
                .isInstanceOf(UserTypeNotFoundException.class);
    }

    @Test
    void delete_sucessoENaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        service.delete(id);
        verify(userRepository).deleteById(id);

        UUID other = UUID.randomUUID();
        when(userRepository.findById(other)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(other)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void changePassword_sucesso() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        when(passwordEncoder.matches("atual", "hashed")).thenReturn(true);
        when(passwordEncoder.encode("novaSenha")).thenReturn("novoHash");
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.changePassword(new ChangePasswordCommand(id, "atual", "novaSenha"));
        verify(userRepository).save(any());
    }

    @Test
    void changePassword_lancaQuandoSenhaAtualIncorreta() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        when(passwordEncoder.matches("errada", "hashed")).thenReturn(false);
        assertThatThrownBy(() -> service.changePassword(
                new ChangePasswordCommand(id, "errada", "novaSenha")))
                .isInstanceOf(InvalidPasswordException.class);
    }

    @Test
    void changePassword_lancaQuandoNovaSenhaFraca() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        when(passwordEncoder.matches("atual", "hashed")).thenReturn(true);
        assertThatThrownBy(() -> service.changePassword(
                new ChangePasswordCommand(id, "atual", "123")))
                .isInstanceOf(InvalidPasswordException.class);
    }

    @Test
    void changePassword_lancaQuandoUsuarioNaoExiste() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.changePassword(
                new ChangePasswordCommand(id, "a", "novaSenha")))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void findById_retornaOuLanca() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing(id)));
        assertThat(service.findById(id).getName()).isEqualTo("Maria");

        UUID other = UUID.randomUUID();
        when(userRepository.findById(other)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(other)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void findByNameEFindAll() {
        when(userRepository.findByNameContainingIgnoreCase("ma")).thenReturn(List.of());
        when(userRepository.findAll()).thenReturn(List.of());
        assertThat(service.findByName("ma")).isEmpty();
        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void validate_sucesso() {
        when(userRepository.findByLogin("maria")).thenReturn(Optional.of(existing(UUID.randomUUID())));
        when(passwordEncoder.matches("senha", "hashed")).thenReturn(true);
        assertThat(service.validate(new LoginCommand("maria", "senha")).getLogin()).isEqualTo("maria");
    }

    @Test
    void validate_lancaQuandoLoginNaoExiste() {
        when(userRepository.findByLogin("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.validate(new LoginCommand("x", "s")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void validate_lancaQuandoSenhaInvalida() {
        when(userRepository.findByLogin("maria")).thenReturn(Optional.of(existing(UUID.randomUUID())));
        when(passwordEncoder.matches("errada", "hashed")).thenReturn(false);
        assertThatThrownBy(() -> service.validate(new LoginCommand("maria", "errada")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
