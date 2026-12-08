package br.senac.sp.petcare.dto;

import java.time.LocalDate;
import java.time.LocalTime;

// record = classe enxuta e imutável para carregar dados de saída (o envelope que sai da API)
// Não possui anotações de validação (@NotBlank, etc.), pois quem valida os dados na entrada é o RequestDTO
public record AgendamentoResponseDTO(
        Long id,
        String tutor,
        String pet,
        String servico,
        LocalDate data,
        LocalTime hora
) {
}