package br.senac.sp.petcare.dto;

import java.math.BigDecimal;

// Envelope de UM item que SAI: o site mostra no resumo da compra
// (nome do produto, quantidade, preco do banco e o subtotal da linha)
public record ItemPedidoResponseDTO(
    Long produtoId,
    String nomeProduto,
    Integer quantidade,
    BigDecimal precoUnitario,
    BigDecimal subtotal) {
}
