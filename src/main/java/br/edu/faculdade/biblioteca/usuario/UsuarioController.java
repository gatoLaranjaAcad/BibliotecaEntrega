package br.edu.faculdade.biblioteca.usuario;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping
    public ResponseEntity<UsuarioService.Conta> cadastrar(@Valid @RequestBody UsuarioService.Cadastro dados,
                                                           UriComponentsBuilder uri) {
        var conta = usuarios.cadastrar(dados);
        return ResponseEntity.created(uri.path("/usuarios/me").build().toUri()).body(conta);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public UsuarioService.Conta perfil(Principal principal) {
        return usuarios.perfil(principal.getName());
    }
}
