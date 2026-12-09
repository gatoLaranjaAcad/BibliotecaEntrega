package br.edu.faculdade.biblioteca.livro;

public record LivroDetalhe(int id, String titulo, String autor, int ano, boolean lido, String resumo,
                           Integer nota, String capaUrl, int generoId, String generoNome) {
}
