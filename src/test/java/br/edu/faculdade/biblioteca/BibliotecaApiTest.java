package br.edu.faculdade.biblioteca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "BIBLIOTECA_TEST_DB_URL", matches = ".+")
class BibliotecaApiTest {
    private static final String SENHA = "leitura-para-teste";

    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate banco;
    @Value("${biblioteca.jwt.segredo}") String segredo;

    @DynamicPropertySource
    static void configurarBancoDeTeste(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> System.getenv("BIBLIOTECA_TEST_DB_URL"));
    }

    @Test
    void autenticaEProtegeRotas() throws Exception {
        String login = cadastrar();
        var hash = banco.queryForObject("select senha from usuario where usuario = ?", String.class, login);
        assertThat(hash).startsWith("$2").isNotEqualTo(SENHA);

        api.perform(get("/livros")).andExpect(status().isUnauthorized());
        api.perform(get("/livros").header(HttpHeaders.AUTHORIZATION, "Bearer invalido"))
                .andExpect(status().isUnauthorized());
        api.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(credenciais(login, "senha-incorreta")))
                .andExpect(status().isUnauthorized());
        api.perform(get("/usuarios/me").header(HttpHeaders.AUTHORIZATION, token(login)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.usuario").value(login))
                .andExpect(jsonPath("$.senha").doesNotExist());

        var expirado = JWT.create()
                .withIssuer("biblioteca-virtual")
                .withSubject(login)
                .withExpiresAt(Instant.now().minusSeconds(60))
                .sign(Algorithm.HMAC256(Base64.getDecoder().decode(segredo)));
        api.perform(get("/livros").header(HttpHeaders.AUTHORIZATION, "Bearer " + expirado))
                .andExpect(status().isUnauthorized());
        api.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/login'].post").exists());
    }

    @Test
    void validaFiltraEIsolaLivrosPorUsuario() throws Exception {
        String leitor = token(cadastrar());
        String outro = token(cadastrar());
        int genero = generoInicial();
        String novo = livro(genero, false, null);
        String lido = livro(genero, true, 5);

        api.perform(post("/livros").header(HttpHeaders.AUTHORIZATION, leitor)
                        .contentType(MediaType.APPLICATION_JSON).content(livro(genero, false, 3)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros").isArray());
        var criacao = api.perform(post("/livros").header(HttpHeaders.AUTHORIZATION, leitor)
                        .contentType(MediaType.APPLICATION_JSON).content(novo))
                .andExpect(status().isCreated()).andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.lido").value(false)).andReturn();
        int id = json.readTree(criacao.getResponse().getContentAsByteArray()).get("id").asInt();
        String caminho = "/livros/" + id;

        api.perform(get(caminho).header(HttpHeaders.AUTHORIZATION, outro)).andExpect(status().isNotFound());
        api.perform(put(caminho).header(HttpHeaders.AUTHORIZATION, outro)
                        .contentType(MediaType.APPLICATION_JSON).content(lido))
                .andExpect(status().isNotFound());
        api.perform(delete(caminho).header(HttpHeaders.AUTHORIZATION, outro)).andExpect(status().isNotFound());
        api.perform(get("/livros").header(HttpHeaders.AUTHORIZATION, outro)).andExpect(jsonPath("$.length()").value(0));
        api.perform(get("/livros").param("busca", "ASSIS").header(HttpHeaders.AUTHORIZATION, leitor))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));

        api.perform(put(caminho).header(HttpHeaders.AUTHORIZATION, leitor)
                        .contentType(MediaType.APPLICATION_JSON).content(lido))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nota").value(5));
        api.perform(get("/livros/estatisticas").header(HttpHeaders.AUTHORIZATION, leitor))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.lidos").value(1)).andExpect(jsonPath("$.mediaNotas").value(5.0));
        api.perform(delete(caminho).header(HttpHeaders.AUTHORIZATION, leitor)).andExpect(status().isNoContent());
        api.perform(get(caminho).header(HttpHeaders.AUTHORIZATION, leitor)).andExpect(status().isNotFound());
    }

    @Test
    void somenteAdminAlteraGenerosESemApagarLivrosVinculados() throws Exception {
        String login = cadastrar();
        String autorizacao = token(login);
        String nome = "Gênero " + UUID.randomUUID();
        String corpo = json.writeValueAsString(java.util.Map.of("nome", nome));

        api.perform(post("/generos").header(HttpHeaders.AUTHORIZATION, autorizacao)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isForbidden());

        banco.update("update usuario set permissao = 'ADMIN' where usuario = ?", login);
        var criacao = api.perform(post("/generos").header(HttpHeaders.AUTHORIZATION, autorizacao)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andReturn();
        int id = json.readTree(criacao.getResponse().getContentAsByteArray()).get("id").asInt();
        String duplicado = json.writeValueAsString(java.util.Map.of("nome", nome.toUpperCase(java.util.Locale.ROOT)));
        api.perform(post("/generos").header(HttpHeaders.AUTHORIZATION, autorizacao)
                        .contentType(MediaType.APPLICATION_JSON).content(duplicado))
                .andExpect(status().isConflict());

        api.perform(post("/livros").header(HttpHeaders.AUTHORIZATION, autorizacao)
                        .contentType(MediaType.APPLICATION_JSON).content(livro(id, false, null)))
                .andExpect(status().isCreated());
        api.perform(delete("/generos/{id}", id).header(HttpHeaders.AUTHORIZATION, autorizacao))
                .andExpect(status().isConflict());
        api.perform(get("/generos/{id}", id).header(HttpHeaders.AUTHORIZATION, autorizacao))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value(nome));
    }

    @Test
    void atualizaHashLegadoNoPrimeiroLogin() throws Exception {
        String login = "legado-" + UUID.randomUUID();
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(SENHA.getBytes(StandardCharsets.UTF_8)));
        banco.update("insert into usuario (nome, usuario, senha) values (?, ?, ?)", "Conta legada", login, hash);

        assertThat(token(login)).startsWith("Bearer ");
        assertThat(banco.queryForObject("select senha from usuario where usuario = ?", String.class, login))
                .startsWith("$2").isNotEqualTo(hash);
        assertThat(token(login)).startsWith("Bearer ");
    }

    private String cadastrar() throws Exception {
        String login = "leitor-" + UUID.randomUUID();
        String corpo = """
                {"nome":"Leitor de Teste","usuario":"%s","senha":"%s","permissao":"ADMIN"}
                """.formatted(login, SENHA);
        api.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.permissao").value("LEITOR"))
                .andExpect(jsonPath("$.senha").doesNotExist());
        return login;
    }

    private String token(String login) throws Exception {
        var resposta = api.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(credenciais(login, SENHA)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tipo").value("Bearer")).andReturn();
        return "Bearer " + json.readTree(resposta.getResponse().getContentAsByteArray()).get("token").asText();
    }

    private String credenciais(String login, String senha) {
        return """
                {"usuario":"%s","senha":"%s"}
                """.formatted(login, senha);
    }

    private int generoInicial() {
        return banco.queryForObject("select id from genero where nome = 'Romance'", Integer.class);
    }

    private String livro(int genero, boolean lido, Integer nota) {
        return """
                {"titulo":"Dom Casmurro","autor":"Machado de Assis","ano":1899,"lido":%s,"nota":%s,"generoId":%d}
                """.formatted(lido, nota, genero);
    }
}
