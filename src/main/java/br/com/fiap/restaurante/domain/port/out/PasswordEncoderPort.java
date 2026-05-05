package br.com.fiap.restaurante.domain.port.out;

/**
 * Port de saida para encoding de senhas. O dominio nao depende de BCrypt
 * diretamente; a infraestrutura fornece a implementacao.
 */
public interface PasswordEncoderPort {
    String encode(String rawPassword);
    boolean matches(String rawPassword, String encodedPassword);
}
