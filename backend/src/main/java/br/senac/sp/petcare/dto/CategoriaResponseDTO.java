package br.senac.sp.petcare.dto;

// record = classe enxuta só para carregar dados.
// O Java cria sozinho o construtor e os métodos de leitura: id() e nome().
// Response = o envelope que SAI: o que o site recebe (aqui já vem o id).
// Não tem validação: quem valida é o Request, na entrada.
public record CategoriaResponseDTO(
    Long id,
    String nome) {
}
