package br.edu.faculdade.biblioteca.livro;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/livros")
@SecurityRequirement(name = "bearerAuth")
public class LivroController {
    private final LivroService livros;

    LivroController(LivroService livros) {
        this.livros = livros;
    }

    @GetMapping
    public List<LivroResumo> listar(Principal principal, @RequestParam(defaultValue = "") String busca) {
        return livros.listar(principal.getName(), busca);
    }

    @GetMapping("/estatisticas")
    public EstatisticasLeitura estatisticas(Principal principal) {
        return livros.estatisticas(principal.getName());
    }

    @GetMapping("/{id}")
    public LivroDetalhe detalhar(Principal principal, @PathVariable int id) {
        return livros.detalhar(principal.getName(), id);
    }

    @PostMapping
    public ResponseEntity<LivroDetalhe> cadastrar(Principal principal, @Valid @RequestBody LivroDados dados,
                                                    UriComponentsBuilder uri) {
        var livro = livros.cadastrar(principal.getName(), dados);
        return ResponseEntity.created(uri.path("/livros/{id}").buildAndExpand(livro.id()).toUri()).body(livro);
    }

    @PutMapping("/{id}")
    public LivroDetalhe atualizar(Principal principal, @PathVariable int id, @Valid @RequestBody LivroDados dados) {
        return livros.atualizar(principal.getName(), id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(Principal principal, @PathVariable int id) {
        livros.excluir(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
