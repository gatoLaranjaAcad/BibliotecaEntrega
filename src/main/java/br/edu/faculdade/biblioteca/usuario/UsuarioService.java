package br.edu.faculdade.biblioteca.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UsuarioService implements UserDetailsService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder senhas) {
        this.usuarios = usuarios;
        this.senhas = senhas;
    }

    @Transactional
    public Conta cadastrar(Cadastro dados) {
        if (dados.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha pode ter até 72 bytes em UTF-8.");
        }
        var usuario = new Usuario(dados.nome().strip(), dados.usuario().strip(), senhas.encode(dados.senha()));
        try {
            return Conta.de(usuarios.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Usuário já cadastrado.", ex);
        }
    }

    public Conta perfil(String login) {
        return Conta.de(buscar(login));
    }

    public Usuario buscar(String login) {
        return usuarios.findByUsuario(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
    }

    @Override
    public UserDetails loadUserByUsername(String login) {
        var usuario = buscar(login);
        return User.withUsername(usuario.getUsuario())
                .password(usuario.getSenha())
                .roles(usuario.getPermissao().name())
                .build();
    }

    @Transactional
    public void migrarSenhaSeNecessario(String login, String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length <= 72) {
            String hashAtual = buscar(login).getSenha();
            if (senhas.upgradeEncoding(hashAtual)) {
                usuarios.atualizarSenha(login, hashAtual, senhas.encode(senha));
            }
        }
    }

    public record Cadastro(
            @NotBlank @Size(min = 3, max = 100) String nome,
            @NotBlank @Size(min = 3, max = 50) String usuario,
            @NotBlank @Size(min = 6, max = 72) String senha) {
        public Cadastro {
            nome = nome == null ? null : nome.strip();
            usuario = usuario == null ? null : usuario.strip();
        }
    }

    public record Conta(int id, String nome, String usuario, Permissao permissao) {
        static Conta de(Usuario usuario) {
            return new Conta(usuario.getId(), usuario.getNome(), usuario.getUsuario(), usuario.getPermissao());
        }
    }
}
