package br.com.fiap.restaurante.infrastructure.adapter.in.web.handler;

import br.com.fiap.restaurante.domain.exception.EmailAlreadyExistsException;
import br.com.fiap.restaurante.domain.exception.InvalidCredentialsException;
import br.com.fiap.restaurante.domain.exception.InvalidPasswordException;
import br.com.fiap.restaurante.domain.exception.MenuItemNotFoundException;
import br.com.fiap.restaurante.domain.exception.RestaurantNotFoundException;
import br.com.fiap.restaurante.domain.exception.UserNotFoundException;
import br.com.fiap.restaurante.domain.exception.UserTypeAlreadyExistsException;
import br.com.fiap.restaurante.domain.exception.UserTypeNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * Trata excecoes de toda a aplicacao retornando respostas no padrao
 * RFC 7807 (ProblemDetail).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final URI BASE_URI = URI.create("https://restaurante-api/errors");

    // ---- 409 Conflito ----
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        return conflict(ex.getMessage(), "/email-conflict");
    }

    @ExceptionHandler(UserTypeAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleUserTypeExists(UserTypeAlreadyExistsException ex) {
        return conflict(ex.getMessage(), "/user-type-conflict");
    }

    // ---- 404 Nao encontrado ----
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleUserNotFound(UserNotFoundException ex) {
        return notFound("Usuario nao encontrado", ex.getMessage(), "/user-not-found");
    }

    @ExceptionHandler(UserTypeNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleUserTypeNotFound(UserTypeNotFoundException ex) {
        return notFound("Tipo de usuario nao encontrado", ex.getMessage(), "/user-type-not-found");
    }

    @ExceptionHandler(RestaurantNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleRestaurantNotFound(RestaurantNotFoundException ex) {
        return notFound("Restaurante nao encontrado", ex.getMessage(), "/restaurant-not-found");
    }

    @ExceptionHandler(MenuItemNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleMenuItemNotFound(MenuItemNotFoundException ex) {
        return notFound("Item de cardapio nao encontrado", ex.getMessage(), "/menu-item-not-found");
    }

    // ---- 401 ----
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleInvalidCredentials(InvalidCredentialsException ex) {
        ProblemDetail pd = build(HttpStatus.UNAUTHORIZED, "Nao autorizado", ex.getMessage(), "/invalid-credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(pd);
    }

    // ---- 400 ----
    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ProblemDetail> handleInvalidPassword(InvalidPasswordException ex) {
        ProblemDetail pd = build(HttpStatus.BAD_REQUEST, "Senha invalida", ex.getMessage(), "/invalid-password");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::fieldErrorToMap)
                .toList();
        ProblemDetail pd = build(HttpStatus.BAD_REQUEST, "Erro de validacao",
                "Existem campos invalidos na requisicao", "/validation");
        pd.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(pd);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneric(Exception ex) {
        ProblemDetail pd = build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado: " + ex.getMessage(), "/internal");
        return ResponseEntity.internalServerError().body(pd);
    }

    private ResponseEntity<ProblemDetail> conflict(String detail, String typeSuffix) {
        ProblemDetail pd = build(HttpStatus.CONFLICT, "Conflito", detail, typeSuffix);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(pd);
    }

    private ResponseEntity<ProblemDetail> notFound(String title, String detail, String typeSuffix) {
        ProblemDetail pd = build(HttpStatus.NOT_FOUND, title, detail, typeSuffix);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
    }

    private ProblemDetail build(HttpStatus status, String title, String detail, String typeSuffix) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setType(URI.create(BASE_URI + typeSuffix));
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        return pd;
    }

    private Map<String, String> fieldErrorToMap(FieldError fe) {
        return Map.of(
                "field", fe.getField(),
                "message", fe.getDefaultMessage() == null ? "valor invalido" : fe.getDefaultMessage()
        );
    }
}
