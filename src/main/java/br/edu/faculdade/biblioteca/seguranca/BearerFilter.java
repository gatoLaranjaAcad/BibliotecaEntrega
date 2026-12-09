package br.edu.faculdade.biblioteca.seguranca;

import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

final class BearerFilter extends OncePerRequestFilter {
    private final TokenService tokens;
    private final UserDetailsService usuarios;
    private final AuthenticationEntryPoint semAutenticacao;

    BearerFilter(TokenService tokens, UserDetailsService usuarios, AuthenticationEntryPoint semAutenticacao) {
        this.tokens = tokens;
        this.usuarios = usuarios;
        this.semAutenticacao = semAutenticacao;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            try {
                var usuario = usuarios.loadUserByUsername(tokens.verificar(authorization.substring(7)));
                var autenticacao = UsernamePasswordAuthenticationToken.authenticated(
                        usuario.getUsername(), null, usuario.getAuthorities());
                var contexto = SecurityContextHolder.createEmptyContext();
                contexto.setAuthentication(autenticacao);
                SecurityContextHolder.setContext(contexto);
            } catch (JWTVerificationException | UsernameNotFoundException ex) {
                SecurityContextHolder.clearContext();
                semAutenticacao.commence(request, response, new BadCredentialsException("Token inválido ou expirado.", ex));
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
