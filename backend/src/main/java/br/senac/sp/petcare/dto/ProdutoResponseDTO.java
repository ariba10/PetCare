package br.senac.sp.petcare.dto;

// BigDecimal = dinheiro exato (centavos certos)
import java.math.BigDecimal;

// record = classe enxuta so para carregar dados; leitura com id(), nome()... (sem "get").
// Response = o envelope que SAI: o que o site recebe para montar o cartao do produto.
// Aqui ja vem o id (o site usa no "ver detalhes" e no carrinho).
// Nao tem validacao: quem valida e o Request, na entrada.
public record ProdutoResponseDTO(
    Long id,
    String nome,
    String descricao,
    BigDecimal preco,
    Integer estoque,
    String imagem,
    // O numero e o NOME da categoria (o nome vira a etiqueta do cartao. Ex.:
    // "Brinquedos")
    Long categoriaId,
    String nomeCategoria) {
}
