package br.senac.sp.petcare.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import br.senac.sp.petcare.dto.AgendamentoRequestDTO;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = {"ADMIN", "VENDEDOR", "COMPRADOR"})
class AgendamentoControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void deveExecutarFluxoCompletoDeAgendamento() throws Exception {
    AgendamentoRequestDTO inicial = agendamento("Ana Souza", "Rex", "Banho e Tosa",
        LocalDate.now().plusDays(10), LocalTime.of(14, 30));

    MvcResult criacao = mockMvc.perform(post("/api/agendamentos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(inicial)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.tutor").value("Ana Souza"))
        .andExpect(jsonPath("$.pet").value("Rex"))
        .andExpect(jsonPath("$.servico").value("Banho e Tosa"))
        .andExpect(jsonPath("$.data").value(inicial.data().toString()))
        .andExpect(jsonPath("$.hora").value("14:30:00"))
        .andReturn();

    long id = objectMapper.readTree(criacao.getResponse().getContentAsString())
        .get("id").asLong();

    mockMvc.perform(get("/api/agendamentos/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.pet").value("Rex"));

    mockMvc.perform(get("/api/agendamentos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(id));

    AgendamentoRequestDTO atualizado = agendamento("Ana Souza", "Rex Jr.", "Consulta Veterinária",
        inicial.data().plusDays(1), LocalTime.of(15, 0));
    mockMvc.perform(put("/api/agendamentos/{id}", id)
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(atualizado)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.pet").value("Rex Jr."))
        .andExpect(jsonPath("$.servico").value("Consulta Veterinária"));

    mockMvc.perform(delete("/api/agendamentos/{id}", id))
        .andExpect(status().isNoContent());

    mockMvc.perform(get("/api/agendamentos/{id}", id))
        .andExpect(status().isNotFound());
  }

  @Test
  void deveRejeitarAgendamentoInvalido() throws Exception {
    AgendamentoRequestDTO nomeEmBranco = agendamento(" ", "Rex", "Banho e Tosa",
        LocalDate.now().plusDays(1), LocalTime.of(14, 30));
    AgendamentoRequestDTO dataPassada = agendamento("Ana Souza", "Rex", "Banho e Tosa",
        LocalDate.now().minusDays(1), LocalTime.of(14, 30));

    mockMvc.perform(post("/api/agendamentos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(nomeEmBranco)))
        .andExpect(status().isBadRequest());

    mockMvc.perform(post("/api/agendamentos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(dataPassada)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveImpedirDoisAgendamentosNoMesmoHorarioEAtualizacaoConflitante() throws Exception {
    LocalDate data = LocalDate.now().plusDays(2);
    LocalTime hora = LocalTime.of(10, 0);
    AgendamentoRequestDTO primeiro = agendamento("Ana Souza", "Rex", "Banho e Tosa", data, hora);
    AgendamentoRequestDTO segundo = agendamento("Joao Silva", "Bidu", "Banho e Tosa",
        data.plusDays(1), hora);

    long primeiroId = criar(primeiro);
    long segundoId = criar(segundo);

    mockMvc.perform(post("/api/agendamentos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(primeiro)))
        .andExpect(status().isConflict())
        .andExpect(status().reason("Horario ja ocupado para este servico"));

    mockMvc.perform(put("/api/agendamentos/{id}", segundoId)
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(primeiro)))
        .andExpect(status().isConflict())
        .andExpect(status().reason("Horario ja ocupado para este servico"));

    mockMvc.perform(get("/api/agendamentos/{id}", segundoId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").value(segundo.data().toString()));

    AgendamentoRequestDTO mesmaVaga = agendamento("Ana Souza", "Rex atualizado",
        "Banho e Tosa", data, hora);
    mockMvc.perform(put("/api/agendamentos/{id}", primeiroId)
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(mesmaVaga)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.pet").value("Rex atualizado"));
  }

  @Test
  void deveRetornar404ParaAgendamentoInexistente() throws Exception {
    AgendamentoRequestDTO dto = agendamento("Ana Souza", "Rex", "Banho e Tosa",
        LocalDate.now().plusDays(1), LocalTime.of(14, 30));

    mockMvc.perform(get("/api/agendamentos/99999"))
        .andExpect(status().isNotFound());

    mockMvc.perform(put("/api/agendamentos/99999")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(dto)))
        .andExpect(status().isNotFound());

    mockMvc.perform(delete("/api/agendamentos/99999"))
        .andExpect(status().isNotFound());
  }

  private long criar(AgendamentoRequestDTO dto) throws Exception {
    MvcResult resultado = mockMvc.perform(post("/api/agendamentos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json(dto)))
        .andExpect(status().isCreated())
        .andReturn();
    return objectMapper.readTree(resultado.getResponse().getContentAsString())
        .get("id").asLong();
  }

  private String json(AgendamentoRequestDTO dto) throws Exception {
    return objectMapper.writeValueAsString(dto);
  }

  private AgendamentoRequestDTO agendamento(String tutor, String pet, String servico,
      LocalDate data, LocalTime hora) {
    return new AgendamentoRequestDTO(tutor, pet, servico, data, hora);
  }
}
