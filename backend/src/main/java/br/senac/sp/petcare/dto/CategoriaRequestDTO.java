package br.senac.sp.petcare.dto;

// "Livro" da validação: traz a etiqueta @NotBlank
import jakarta.validation.constraints.NotBlank;

// record = classe enxuta só para carregar dados.
// O Java cria sozinho o construtor e o método de leitura: nome() (sem "get").
// Request = o envelope que ENTRA: só o que o cliente envia (sem id).
public record CategoriaRequestDTO(
    // @NotBlank = recusa nome nulo, vazio ou só com espaços
    @NotBlank String nome) {
}
