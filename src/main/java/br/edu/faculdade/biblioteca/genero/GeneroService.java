package br.edu.faculdade.biblioteca.genero;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class GeneroService {
    private final GeneroRepository generos;

    GeneroService(GeneroRepository generos) {
        this.generos = generos;
    }

    public List<Resumo> listar() {
        return generos.findAllByOrderByNomeAsc().stream().map(Resumo::de).toList();
    }

    public Resumo detalhar(int id) {
        return Resumo.de(buscar(id));
    }

    public Genero buscar(int id) {
        return generos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gênero não encontrado."));
    }

    @Transactional
    public Resumo cadastrar(Dados dados) {
        return salvar(new Genero(dados.nome().strip()));
    }

    @Transactional
    public Resumo atualizar(int id, Dados dados) {
        var genero = buscar(id);
        genero.renomear(dados.nome().strip());
        return salvar(genero);
    }

    @Transactional
    public void excluir(int id) {
        generos.delete(buscar(id));
        try {
            generos.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O gênero ainda está vinculado a livros.", ex);
        }
    }

    private Resumo salvar(Genero genero) {
        try {
            return Resumo.de(generos.saveAndFlush(genero));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este gênero já está cadastrado.", ex);
        }
    }

    public record Dados(@NotBlank @Size(max = 100) String nome) {
    }

    public record Resumo(int id, String nome) {
        public static Resumo de(Genero genero) {
            return new Resumo(genero.getId(), genero.getNome());
        }
    }
}
