package br.edu.faculdade.biblioteca.livro;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.time.Year;

public record LivroDados(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Size(max = 150) String autor,
        @NotNull @Positive Integer ano,
        @NotNull Boolean lido,
        String resumo,
        @Min(0) @Max(5) Integer nota,
        @Size(max = 255) String capaUrl,
        @NotNull @Positive Integer generoId) {
    @AssertTrue(message = "O ano não pode ser posterior ao ano atual.")
    @JsonIgnore
    public boolean isAnoValido() {
        return ano == null || ano <= Year.now().getValue();
    }

    @AssertTrue(message = "Informe uma nota de 0 a 5 somente para livros lidos.")
    @JsonIgnore
    public boolean isNotaCompativelComLeitura() {
        return lido == null || lido == (nota != null);
    }
}
