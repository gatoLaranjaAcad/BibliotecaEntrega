package br.edu.faculdade.biblioteca.livro;

import br.edu.faculdade.biblioteca.genero.Genero;
import br.edu.faculdade.biblioteca.usuario.Usuario;
import jakarta.persistence.*;

@Entity
@Table(name = "livro")
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 150)
    private String autor;

    @Column(nullable = false)
    private int ano;

    @Column(nullable = false)
    private boolean lido;

    @Column(columnDefinition = "text")
    private String resumo;

    private Integer nota;

    @Column(name = "capa_url", length = 255)
    private String capaUrl;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "genero_id", nullable = false)
    private Genero genero;

    protected Livro() {
    }

    Livro(Usuario usuario) {
        this.usuario = usuario;
    }

    void atualizar(LivroDados dados, Genero genero) {
        titulo = dados.titulo().strip();
        autor = dados.autor().strip();
        ano = dados.ano();
        lido = dados.lido();
        resumo = dados.resumo();
        nota = dados.nota();
        capaUrl = dados.capaUrl();
        this.genero = genero;
    }

    LivroDetalhe detalhar() {
        return new LivroDetalhe(id, titulo, autor, ano, lido, resumo, nota, capaUrl, genero.getId(), genero.getNome());
    }
}
