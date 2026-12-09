package br.edu.faculdade.biblioteca.genero;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/generos")
@SecurityRequirement(name = "bearerAuth")
public class GeneroController {
    private final GeneroService generos;

    GeneroController(GeneroService generos) {
        this.generos = generos;
    }

    @GetMapping
    public List<GeneroService.Resumo> listar() {
        return generos.listar();
    }

    @GetMapping("/{id}")
    public GeneroService.Resumo detalhar(@PathVariable int id) {
        return generos.detalhar(id);
    }

    @PostMapping
    public ResponseEntity<GeneroService.Resumo> cadastrar(@Valid @RequestBody GeneroService.Dados dados,
                                                          UriComponentsBuilder uri) {
        var genero = generos.cadastrar(dados);
        return ResponseEntity.created(uri.path("/generos/{id}").buildAndExpand(genero.id()).toUri()).body(genero);
    }

    @PutMapping("/{id}")
    public GeneroService.Resumo atualizar(@PathVariable int id, @Valid @RequestBody GeneroService.Dados dados) {
        return generos.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable int id) {
        generos.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
