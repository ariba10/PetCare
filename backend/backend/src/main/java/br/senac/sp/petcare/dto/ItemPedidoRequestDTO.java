package br.senac.sp.petcare.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Envelope de UM item que o site manda (cada item do petcare_carrinho):
// so o id do produto e a quantidade. O PRECO NAO VEM do navegador.
public record ItemPedidoRequestDTO(
    @NotNull Long produtoId,
    // @Positive = quantidade maior que zero (nao se compra 0 nem -1 racao)
    @NotNull @Positive Integer quantidade) {
}
