package br.senac.sp.petcare.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

// O robo do Contato: faz pedidos HTTP de mentirinha (MockMvc) ao /api/contatos e confere as respostas.
// @SpringBootTest = liga o app inteiro (com o banco de TESTE, em memoria)
// @AutoConfigureMockMvc = da ao robo o "navegador de mentirinha" (MockMvc)
// @Transactional = tudo o que o robo grava e desfeito no fim de cada teste
// Sem @WithMockUser na classe: cada teste escolhe quem ele finge ser (visitante, comprador ou admin)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ContatoControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  // A mensagem de exemplo, igual a do formulario "Fale conosco"
  private static final String MENSAGEM_OK = "{\"nome\":\"Maria Silva\",\"email\":\"maria@email.com\",\"mensagem\":\"Voces abrem no domingo?\"}";

  // 1. VISITANTE (sem login) manda mensagem -> 201, com id e a hora carimbada
  // pelo servidor
  @Test
  void visitanteEnviaMensagem201() throws Exception {
    mockMvc.perform(post("/api/contatos").contentType(MediaType.APPLICATION_JSON).content(MENSAGEM_OK))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.dataHora").exists())
        .andExpect(jsonPath("$.nome").value("Maria Silva"));
  }

  // 2. E-mail sem cara de e-mail (sem @) -> 400 (o @Email do envelope barra na
  // porta)
  @Test
  void emailInvalido400() throws Exception {
    mockMvc.perform(post("/api/contatos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nome\":\"Maria\",\"email\":\"maria\",\"mensagem\":\"oi\"}"))
        .andExpect(status().isBadRequest());
  }

  // 3. Mensagem com 1001 letras -> 400 (o @Size(max = 1000) barra na porta)
  @Test
  void mensagemGrandeDemais400() throws Exception {
    String grande = "a".repeat(1001);
    mockMvc.perform(post("/api/contatos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nome\":\"Maria\",\"email\":\"m@e.com\",\"mensagem\":\"" + grande + "\"}"))
        .andExpect(status().isBadRequest());
  }

  // 4. VISITANTE tenta ler as mensagens -> 403 (a portaria so deixa o ADMIN)
  @Test
  void visitanteNaoLeMensagens403() throws Exception {
    mockMvc.perform(get("/api/contatos")).andExpect(status().isForbidden());
  }

  // 5. COMPRADOR logado tenta ler as mensagens -> 403 (logado nao basta: tem que
  // ser ADMIN)
  @Test
  @WithMockUser(roles = "COMPRADOR")
  void compradorNaoLeMensagens403() throws Exception {
    mockMvc.perform(get("/api/contatos")).andExpect(status().isForbidden());
  }

  // 6. ADMIN: lista (200), busca pelo id (200), NAO consegue alterar (nao existe
  // PUT),
  // apaga (204) e depois a mensagem nao existe mais (404)
  @Test
  @WithMockUser(roles = "ADMIN")
  void adminListaBuscaEApaga() throws Exception {
    MvcResult criacao = mockMvc.perform(post("/api/contatos")
        .contentType(MediaType.APPLICATION_JSON).content(MENSAGEM_OK))
        .andExpect(status().isCreated())
        .andReturn();
    long id = objectMapper.readTree(criacao.getResponse().getContentAsString()).get("id").asLong();

    mockMvc.perform(get("/api/contatos")).andExpect(status().isOk());
    mockMvc.perform(get("/api/contatos/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("maria@email.com"));
    mockMvc.perform(put("/api/contatos/{id}", id).contentType(MediaType.APPLICATION_JSON).content(MENSAGEM_OK))
        .andExpect(status().is4xxClientError());
    mockMvc.perform(delete("/api/contatos/{id}", id)).andExpect(status().isNoContent());
    mockMvc.perform(get("/api/contatos/{id}", id)).andExpect(status().isNotFound());
  }
}