package br.com.fiap.restaurante.infrastructure.adapter.in.web.v1;

import br.com.fiap.restaurante.domain.model.User;
import br.com.fiap.restaurante.domain.port.in.LoginCommand;
import br.com.fiap.restaurante.domain.port.in.ValidateLoginUseCase;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.LoginRequest;
import br.com.fiap.restaurante.infrastructure.adapter.in.web.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacao", description = "Validacao de login do usuario")
public class AuthController {

    private final ValidateLoginUseCase validateLoginUseCase;

    public AuthController(ValidateLoginUseCase validateLoginUseCase) {
        this.validateLoginUseCase = validateLoginUseCase;
    }

    @Operation(summary = "Valida login e senha. Retorna 200 com dados basicos se valido; 401 se invalido")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login valido"),
            @ApiResponse(responseCode = "401", description = "Login ou senha invalidos",
                    content = @Content(examples = @ExampleObject(value = """
                            { "type": "about:blank", "title": "Nao autorizado",
                              "status": 401, "detail": "Login ou senha invalidos" }""")))
    })
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        User user = validateLoginUseCase.validate(new LoginCommand(request.login(), request.password()));
        return LoginResponse.success(user.getId(), user.getName(),
                user.getType() == null ? null : user.getType().getName());
    }
}
