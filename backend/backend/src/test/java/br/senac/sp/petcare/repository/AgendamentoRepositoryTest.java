package br.senac.sp.petcare.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.senac.sp.petcare.model.Agendamento;

@DataJpaTest
class AgendamentoRepositoryTest {

  @Autowired
  private AgendamentoRepository agendamentoRepository;

  @Test
  void deveSalvarEBuscarAgendamento() {
    Agendamento agendamento = novoAgendamento();

    Agendamento salvo = agendamentoRepository.save(agendamento);

    assertThat(salvo.getId()).isNotNull();
    assertThat(agendamentoRepository.findById(salvo.getId()))
        .isPresent()
        .get()
        .satisfies(encontrado -> {
          assertThat(encontrado.getTutor()).isEqualTo("Ana Souza");
          assertThat(encontrado.getPet()).isEqualTo("Rex");
          assertThat(encontrado.getServico()).isEqualTo("Banho e Tosa");
          assertThat(encontrado.getData()).isEqualTo(LocalDate.of(2026, 12, 10));
          assertThat(encontrado.getHora()).isEqualTo(LocalTime.of(14, 30));
        });
  }

  @Test
  void deveEncontrarHorarioOcupadoPeloServicoDataEHora() {
    agendamentoRepository.save(novoAgendamento());

    assertThat(agendamentoRepository.existsByServicoAndDataAndHora(
        "Banho e Tosa", LocalDate.of(2026, 12, 10), LocalTime.of(14, 30)))
        .isTrue();
    assertThat(agendamentoRepository.existsByServicoAndDataAndHora(
        "Consulta Veterinária", LocalDate.of(2026, 12, 10), LocalTime.of(14, 30)))
        .isFalse();
    assertThat(agendamentoRepository.existsByServicoAndDataAndHora(
        "Banho e Tosa", LocalDate.of(2026, 12, 11), LocalTime.of(14, 30)))
        .isFalse();
    assertThat(agendamentoRepository.existsByServicoAndDataAndHora(
        "Banho e Tosa", LocalDate.of(2026, 12, 10), LocalTime.of(15, 0)))
        .isFalse();
  }

  private Agendamento novoAgendamento() {
    Agendamento agendamento = new Agendamento();
    agendamento.setTutor("Ana Souza");
    agendamento.setPet("Rex");
    agendamento.setServico("Banho e Tosa");
    agendamento.setData(LocalDate.of(2026, 12, 10));
    agendamento.setHora(LocalTime.of(14, 30));
    return agendamento;
  }
}
