package br.senac.sp.petcare.dto;

// BigDecimal = dinheiro exato (centavos certos)
import java.math.BigDecimal;

// "Livro" da validacao: as etiquetas que barram dado errado (resposta 400)
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// record = classe enxuta so para carregar dados; leitura com nome(), preco()... (sem "get").
// Request = o envelope que ENTRA, vindo do formulario do site (sem id: quem numera e o banco).
public record ProdutoRequestDTO(

    // @NotBlank = recusa texto nulo, vazio ou so com espacos
    @NotBlank String nome,

    // Descricao e opcional (pode vir vazia)
    String descricao,

    // @NotNull = numero nao pode faltar (@NotBlank e so para texto)
    // @Positive = maior que zero (nem gratis, nem negativo)
    @NotNull @Positive BigDecimal preco,

    // @Min(value = 0) = no minimo zero (estoque zerado pode; negativo, nao)
    @NotNull @Min(value = 0) Integer estoque,

    // Caminho da foto. Ex.: "images/produto1.png" (opcional)
    String imagem,

    // So o NUMERO da categoria escolhida no menu do site. Ex.: 1 = Alimentacao
    @NotNull Long categoriaId) {
}
