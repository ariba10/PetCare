package br.senac.sp.petcare.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

// Envelope do PEDIDO que o site manda ao clicar em "Confirmar pedido" (revisao.js)
// (O "compradorId" SAIU: quem compra agora vem do CRACHA (token), e nao do
// envelope. Assim ninguem compra "em nome" de outra pessoa.)
public record PedidoRequestDTO(

        // Endereco ja montado em texto (o revisao.js junta os campos do
        // petcare_entrega)
        @NotBlank String endereco,

        // A descricao do petcare_pagamento. Ex.: "Boleto Bancario", "PIX"
        @NotBlank String formaPagamento,

        // @NotEmpty = a lista NAO pode vir vazia (nao existe pedido com carrinho vazio)
        // @Valid = confere TAMBEM cada item da lista (produtoId e quantidade)
        @NotEmpty List<@Valid ItemPedidoRequestDTO> itens) {
}
