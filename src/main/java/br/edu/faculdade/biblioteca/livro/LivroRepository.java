package br.edu.faculdade.biblioteca.livro;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface LivroRepository extends JpaRepository<Livro, Integer> {
    @Query("""
            select new br.edu.faculdade.biblioteca.livro.LivroResumo(
                l.id, l.titulo, l.autor, l.ano, l.lido, l.nota, g.id, g.nome)
            from Livro l join l.genero g
            where l.usuario.usuario = :login
              and (locate(lower(:busca), lower(l.titulo)) > 0 or locate(lower(:busca), lower(l.autor)) > 0)
            order by l.titulo, l.id
            """)
    List<LivroResumo> listarPorUsuario(String login, String busca);

    @EntityGraph(attributePaths = "genero")
    Optional<Livro> findByIdAndUsuarioUsuario(int id, String login);

    @Query("""
            select new br.edu.faculdade.biblioteca.livro.EstatisticasLeitura(
                count(l), coalesce(sum(case when l.lido then 1L else 0L end), 0L),
                coalesce(sum(case when l.lido then 0L else 1L end), 0L),
                coalesce(avg(case when l.lido then l.nota else null end), 0.0D))
            from Livro l
            where l.usuario.usuario = :login
            """)
    EstatisticasLeitura estatisticas(String login);
}
