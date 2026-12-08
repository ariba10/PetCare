package br.senac.sp.petcare.dto;

import java.time.LocalDateTime;

// record = classe enxuta para os dados de SAIDA (o envelope que a API devolve)
// Sem anotacoes de validacao: quem valida a entrada e o RequestDTO
public record ContatoResponseDTO(
    Long id,
    String nome,
    String email,
    String mensagem,
    LocalDateTime dataHora) {
}