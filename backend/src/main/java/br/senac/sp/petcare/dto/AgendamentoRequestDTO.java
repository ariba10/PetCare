package br.senac.sp.petcare.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// record = classe enxuta e imutável para carregar dados de entrada (o envelope que entra na API)
public record AgendamentoRequestDTO(

        // @NotBlank = recusa nomes nulos, vazios ou só com espaços em branco
        @NotBlank String tutor,

        @NotBlank String pet,

        @NotBlank String servico,

        // @NotNull = exige o preenchimento; @FutureOrPresent = impede agendamentos em datas passadas
        @NotNull @FutureOrPresent LocalDate data,

        @NotNull LocalTime hora
) {
}
