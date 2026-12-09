package br.edu.faculdade.biblioteca.seguranca;

import br.edu.faculdade.biblioteca.usuario.UsuarioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {
    private final AuthenticationManager autenticacao;
    private final TokenService tokens;
    private final UsuarioService usuarios;

    public LoginController(AuthenticationManager autenticacao, TokenService tokens, UsuarioService usuarios) {
        this.autenticacao = autenticacao;
        this.tokens = tokens;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenService.Token> login(@Valid @RequestBody Credenciais dados) {
        var resultado = autenticacao.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(dados.usuario().strip(), dados.senha()));
        var usuario = (UserDetails) resultado.getPrincipal();
        usuarios.migrarSenhaSeNecessario(usuario.getUsername(), dados.senha());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tokens.gerar(usuario));
    }

    public record Credenciais(@NotBlank @Size(max = 50) String usuario, @NotBlank String senha) {
    }
}
