package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.User;

public interface ValidateLoginUseCase {
    /**
     * Valida login e senha. Lanca InvalidCredentialsException se invalidos.
     * @return Usuario autenticado.
     */
    User validate(LoginCommand command);
}
