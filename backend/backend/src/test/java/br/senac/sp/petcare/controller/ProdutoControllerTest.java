package br.senac.sp.petcare.controller;

// "Atalhos" do MockMvc: get, post, put, delete (os pedidos) e status, jsonPath (as conferencias)
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.senac.sp.petcare.dto.ProdutoRequestDTO;
import br.senac.sp.petcare.model.Categoria;
import br.senac.sp.petcare.model.Produto;
import br.senac.sp.petcare.repository.CategoriaRepository;
import br.senac.sp.petcare.repository.ProdutoRepository;
import tools.jackson.databind.ObjectMapper;

// @SpringBootTest        = liga a loja INTEIRA (teste de INTEGRACAO, nao de unidade)
// @AutoConfigureMockMvc  = prepara o MockMvc: um "Postman invisivel" (sem ligar a porta 8080)
// @Transactional         = botao de DESFAZER: no fim de cada teste, apaga o que ele gravou
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
// @WithMockUser = cracha de MENTIRINHA (tutorial 12): o robo passa pela catraca
// como VENDEDOR, o perfil minimo que a regra pede para criar/alterar/apagar
// produto
@WithMockUser(roles = "VENDEDOR")
class ProdutoControllerTest {

  // @Autowired nos campos: em TESTE pode (quem cria esta classe e o JUnit, nao o
  // Spring)
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ProdutoRepository produtoRepository;

  @Autowired
  private CategoriaRepository categoriaRepository;

  // Transforma o envelope Java em texto JSON (igual ao que o site manda)
  @Autowired
  private ObjectMapper objectMapper;

  // A prateleira que todo produto do teste vai usar (a chave estrangeira)
  private Categoria categoriaPadrao;

  // @BeforeEach = roda ANTES DE CADA @Test: monta a prateleira "Brinquedos"
  @BeforeEach
  void setUp() {
    Categoria categoria = new Categoria();
    categoria.setNome("Brinquedos");
    categoriaPadrao = categoriaRepository.save(categoria);
  }

  // AJUDANTE: poe um produto direto no banco (para os testes de listar, buscar,
  // alterar, apagar)
  private Produto produtoNoBanco(String nome, String preco) {
    Produto p = new Produto();
    p.setNome(nome);
    p.setDescricao("Produto de teste");
    p.setPreco(new BigDecimal(preco));
    p.setEstoque(10);
    p.setImagem("images/produto1.png");
    p.setCategoria(categoriaPadrao);
    return produtoRepository.save(p);
  }

  // CASO 1 (Lista 2 Q5 e Q6): criar produto -> 201, com id e nome da categoria
  @Test
  void deveCriarProdutoComSucesso() throws Exception {
    // 1. PREPARACAO: o envelope que o site mandaria, virado texto JSON
    ProdutoRequestDTO dto = new ProdutoRequestDTO("Bola de borracha", "Bola macia",
        new BigDecimal("25.90"), 10, "images/produto2.png", categoriaPadrao.getId());
    String json = objectMapper.writeValueAsString(dto);

    // 2. ACAO: o POST
    mockMvc.perform(post("/api/produtos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        // 3. VERIFICACAO: a resposta e a esperada?
        .andExpect(status().isCreated()) // 201
        .andExpect(jsonPath("$.id").exists()) // o banco gerou o id
        .andExpect(jsonPath("$.nome").value("Bola de borracha"))
        .andExpect(jsonPath("$.nomeCategoria").value("Brinquedos")); // o gerente achou a prateleira
  }

  // CASO 2 (Lista 2 Q12): preco negativo -> 400 (barrado na porta pelo @Positive
  // do envelope)
  @Test
  void deveRetornarErro400AoCriarProdutoComPrecoNegativo() throws Exception {
    ProdutoRequestDTO dto = new ProdutoRequestDTO("Osso", "Osso de borracha",
        new BigDecimal("-10.00"), 5, "images/produto3.png", categoriaPadrao.getId());

    mockMvc.perform(post("/api/produtos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isBadRequest()); // 400
  }

  // CASO 3 (regra do gerente): prateleira que nao existe -> 400 "Categoria
  // inexistente"
  @Test
  void deveRetornarErro400QuandoCategoriaNaoExiste() throws Exception {
    ProdutoRequestDTO dto = new ProdutoRequestDTO("Coleira", "Coleira azul",
        new BigDecimal("30.00"), 5, "images/produto5.png", 99999L);

    mockMvc.perform(post("/api/produtos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isBadRequest()) // 400
        .andExpect(status().reason("Categoria inexistente")); // a frase do gerente
  }

  // CASO 4 (Lista 2 Q7): listar -> 200, e o produto guardado aparece na posicao
  // [0]
  @Test
  void deveListarTodosOsProdutos() throws Exception {
    produtoNoBanco("Mordedor", "45.90"); // prepara o banco com 1 produto

    mockMvc.perform(get("/api/produtos"))
        .andExpect(status().isOk()) // 200
        .andExpect(jsonPath("$[0].nome").value("Mordedor")); // posicao zero da lista
  }

  // CASO 5 (Lista 2 Q8): buscar pelo id -> 200
  @Test
  void deveBuscarProdutoPorId() throws Exception {
    Produto salvo = produtoNoBanco("Arranhador", "39.90"); // guarda para saber o id real

    mockMvc.perform(get("/api/produtos/" + salvo.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value("Arranhador"));
  }

  // CASO 6: buscar um id que nao existe -> 404
  @Test
  void deveRetornar404AoBuscarProdutoInexistente() throws Exception {
    mockMvc.perform(get("/api/produtos/99999"))
        .andExpect(status().isNotFound()); // 404
  }

  // CASO 7 (Lista 2 Q9): alterar o preco -> 200, com o preco novo
  @Test
  void deveAtualizarProduto() throws Exception {
    Produto salvo = produtoNoBanco("Coleira", "30.00");
    ProdutoRequestDTO dto = new ProdutoRequestDTO("Coleira", "Coleira azul",
        new BigDecimal("35.00"), 10, "images/produto5.png", categoriaPadrao.getId());

    mockMvc.perform(put("/api/produtos/" + salvo.getId())
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.preco").value(35.0)); // o preco mudou
  }

  // CASO 8 (Lista 2 Q10): apagar -> 204, e depois buscar o mesmo id -> 404
  @Test
  void deveApagarProduto() throws Exception {
    Produto salvo = produtoNoBanco("Shampoo", "29.90");

    mockMvc.perform(delete("/api/produtos/" + salvo.getId()))
        .andExpect(status().isNoContent()); // 204

    // Confirma que apagou mesmo: buscar de novo da 404
    mockMvc.perform(get("/api/produtos/" + salvo.getId()))
        .andExpect(status().isNotFound()); // 404
  }

  // CASO 9 (SEGURANCA): COMPRADOR tentando cadastrar produto -> 403 (Forbidden)
  // O @WithMockUser do metodo vale MAIS que o da classe: aqui o cracha e de
  // COMPRADOR
  @Test
  @WithMockUser(roles = "COMPRADOR")
  void deveRetornar403QuandoCompradorCriaProduto() throws Exception {
    ProdutoRequestDTO dto = new ProdutoRequestDTO("Bola", "Bola macia",
        new BigDecimal("25.90"), 10, "images/produto2.png", categoriaPadrao.getId());

    mockMvc.perform(post("/api/produtos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isForbidden()); // 403
  }

  // CASO 10 (SEGURANCA): VISITANTE (sem login) ve a vitrine -> 200
  // @WithAnonymousUser = o robo entra SEM cracha nenhum
  @Test
  @WithAnonymousUser
  void deveListarProdutosSemLogin() throws Exception {
    produtoNoBanco("Mordedor", "45.90");

    mockMvc.perform(get("/api/produtos"))
        .andExpect(status().isOk()); // 200: a vitrine e aberta
  }

}
