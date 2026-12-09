package br.edu.faculdade.biblioteca.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

final class SenhasBiblioteca implements PasswordEncoder {
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    @Override
    public String encode(CharSequence senha) {
        return bcrypt.encode(senha);
    }

    @Override
    public boolean matches(CharSequence senha, String hash) {
        if (legado(hash)) {
            return MessageDigest.isEqual(sha256(senha), HexFormat.of().parseHex(hash));
        }
        return cabeNoBCrypt(senha) && bcrypt.matches(senha, hash);
    }

    @Override
    public boolean upgradeEncoding(String hash) {
        return legado(hash) || bcrypt.upgradeEncoding(hash);
    }

    private boolean legado(String hash) {
        return hash != null && hash.matches("[a-f0-9]{64}");
    }

    private boolean cabeNoBCrypt(CharSequence senha) {
        return senha.toString().getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private byte[] sha256(CharSequence senha) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(senha.toString().getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 indisponível.", ex);
        }
    }
}
