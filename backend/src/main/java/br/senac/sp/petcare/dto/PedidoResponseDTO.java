package br.senac.sp.petcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Envelope do PEDIDO que SAI: o que o confirmacao.html e o admin.html mostram
// (numero, data e hora, cliente, pagamento, codigo do boleto, itens, subtotal, frete e total)
public record PedidoResponseDTO(
        Long id,
        String numero,
        LocalDateTime dataHora,
        String nomeComprador,
        String endereco,
        String formaPagamento,
        String codigoBoleto, // so no boleto; nos outros pagamentos vem null
        List<ItemPedidoResponseDTO> itens,
        BigDecimal subtotal,
        BigDecimal frete,
        BigDecimal total) {
}