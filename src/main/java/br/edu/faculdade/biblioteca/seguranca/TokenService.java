package br.edu.faculdade.biblioteca.seguranca;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private static final String EMISSOR = "biblioteca-virtual";
    private final Algorithm algoritmo;
    private final JWTVerifier verificador;

    public TokenService(@Value("${biblioteca.jwt.segredo}") String segredo) {
        byte[] chave = Base64.getDecoder().decode(segredo);
        if (chave.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET precisa ter pelo menos 32 bytes codificados em Base64.");
        }
        algoritmo = Algorithm.HMAC256(chave);
        verificador = JWT.require(algoritmo)
                .withIssuer(EMISSOR)
                .withClaimPresence("sub")
                .withClaimPresence("exp")
                .build();
    }

    public Token gerar(UserDetails usuario) {
        Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expiraEm = agora.plus(2, ChronoUnit.HOURS);
        String[] permissoes = usuario.getAuthorities().stream().map(GrantedAuthority::getAuthority).toArray(String[]::new);
        String token = JWT.create()
                .withIssuer(EMISSOR)
                .withSubject(usuario.getUsername())
                .withArrayClaim("permissoes", permissoes)
                .withIssuedAt(agora)
                .withExpiresAt(expiraEm)
                .sign(algoritmo);
        return new Token(token, "Bearer", expiraEm);
    }

    public String verificar(String token) {
        return verificador.verify(token).getSubject();
    }

    public record Token(String token, String tipo, Instant expiraEm) {
    }
}
