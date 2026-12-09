package br.edu.faculdade.biblioteca.usuario;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsuario(String usuario);

    @Modifying
    @Query("update Usuario u set u.senha = :nova where u.usuario = :usuario and u.senha = :anterior")
    int atualizarSenha(String usuario, String anterior, String nova);
}
