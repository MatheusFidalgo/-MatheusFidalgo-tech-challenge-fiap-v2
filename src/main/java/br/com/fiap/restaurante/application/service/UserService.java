package br.com.fiap.restaurante.application.service;

import br.com.fiap.restaurante.domain.exception.EmailAlreadyExistsException;
import br.com.fiap.restaurante.domain.exception.InvalidCredentialsException;
import br.com.fiap.restaurante.domain.exception.InvalidPasswordException;
import br.com.fiap.restaurante.domain.exception.UserNotFoundException;
import br.com.fiap.restaurante.domain.exception.UserTypeNotFoundException;
import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.domain.model.UserType;
import br.com.fiap.restaurante.domain.port.in.*;
import br.com.fiap.restaurante.domain.port.out.PasswordEncoderPort;
import br.com.fiap.restaurante.domain.port.out.UserRepositoryPort;
import br.com.fiap.restaurante.domain.port.out.UserTypeRepositoryPort;

import java.util.List;
import java.util.UUID;

/**
 * Implementa os use cases relacionados a usuario.
 * Camada de aplicacao: orquestra dominio e ports de saida. POJO, sem Spring.
 */
public class UserService implements
        CreateUserUseCase,
        UpdateUserUseCase,
        DeleteUserUseCase,
        ChangePasswordUseCase,
        FindUserUseCase,
        ValidateLoginUseCase,
        AssignUserTypeUseCase {

    private final UserRepositoryPort userRepository;
    private final UserTypeRepositoryPort userTypeRepository;
    private final PasswordEncoderPort passwordEncoder;

    public UserService(UserRepositoryPort userRepository,
                       UserTypeRepositoryPort userTypeRepository,
                       PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.userTypeRepository = userTypeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User create(CreateUserCommand cmd) {
        if (userRepository.existsByEmail(cmd.email())) {
            throw new EmailAlreadyExistsException(cmd.email());
        }
        validatePasswordStrength(cmd.password());

        UserType type = userTypeRepository.findById(cmd.userTypeId())
                .orElseThrow(() -> new UserTypeNotFoundException(cmd.userTypeId()));

        String encoded = passwordEncoder.encode(cmd.password());

        User user = User.create(cmd.name(), cmd.email(), cmd.login(), encoded,
                cmd.address(), type);

        return userRepository.save(user);
    }

    @Override
    public User update(UpdateUserCommand cmd) {
        User user = userRepository.findById(cmd.id())
                .orElseThrow(() -> new UserNotFoundException(cmd.id()));

        if (!user.getEmail().equalsIgnoreCase(cmd.email())
                && userRepository.existsByEmail(cmd.email())) {
            throw new EmailAlreadyExistsException(cmd.email());
        }

        user.updateInfo(cmd.name(), cmd.email(), cmd.login(), cmd.address());
        return userRepository.save(user);
    }

    @Override
    public User assignType(UUID userId, UUID userTypeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        UserType type = userTypeRepository.findById(userTypeId)
                .orElseThrow(() -> new UserTypeNotFoundException(userTypeId));

        user.assignType(type);
        return userRepository.save(user);
    }

    @Override
    public void delete(UUID id) {
        if (userRepository.findById(id).isEmpty()) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public void changePassword(ChangePasswordCommand cmd) {
        User user = userRepository.findById(cmd.id())
                .orElseThrow(() -> new UserNotFoundException(cmd.id()));

        if (!passwordEncoder.matches(cmd.currentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Senha atual incorreta");
        }
        validatePasswordStrength(cmd.newPassword());

        user.changePassword(passwordEncoder.encode(cmd.newPassword()));
        userRepository.save(user);
    }

    @Override
    public User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public List<User> findByName(String name) {
        return userRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User validate(LoginCommand cmd) {
        User user = userRepository.findByLogin(cmd.login())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(cmd.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        return user;
    }

    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            throw new InvalidPasswordException("Senha deve ter ao menos 6 caracteres");
        }
    }
}
