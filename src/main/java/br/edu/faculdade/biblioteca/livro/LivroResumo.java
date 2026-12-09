package br.edu.faculdade.biblioteca.livro;

public record LivroResumo(int id, String titulo, String autor, int ano, boolean lido, Integer nota,
                          int generoId, String generoNome) {
}
