package br.edu.faculdade.biblioteca.livro;

import br.edu.faculdade.biblioteca.genero.GeneroService;
import br.edu.faculdade.biblioteca.usuario.UsuarioService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class LivroService {
    private final LivroRepository livros;
    private final UsuarioService usuarios;
    private final GeneroService generos;

    LivroService(LivroRepository livros, UsuarioService usuarios, GeneroService generos) {
        this.livros = livros;
        this.usuarios = usuarios;
        this.generos = generos;
    }

    public List<LivroResumo> listar(String login, String busca) {
        return livros.listarPorUsuario(login, busca.strip());
    }

    public LivroDetalhe detalhar(String login, int id) {
        return buscar(login, id).detalhar();
    }

    public EstatisticasLeitura estatisticas(String login) {
        return livros.estatisticas(login);
    }

    @Transactional
    public LivroDetalhe cadastrar(String login, LivroDados dados) {
        var livro = new Livro(usuarios.buscar(login));
        livro.atualizar(dados, generos.buscar(dados.generoId()));
        return livros.save(livro).detalhar();
    }

    @Transactional
    public LivroDetalhe atualizar(String login, int id, LivroDados dados) {
        var livro = buscar(login, id);
        livro.atualizar(dados, generos.buscar(dados.generoId()));
        return livro.detalhar();
    }

    @Transactional
    public void excluir(String login, int id) {
        livros.delete(buscar(login, id));
    }

    private Livro buscar(String login, int id) {
        return livros.findByIdAndUsuarioUsuario(id, login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado."));
    }
}
