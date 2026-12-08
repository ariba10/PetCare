package br.senac.sp.petcare.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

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

import br.senac.sp.petcare.dto.ItemPedidoRequestDTO;
import br.senac.sp.petcare.dto.PedidoRequestDTO;
import br.senac.sp.petcare.model.Categoria;
import br.senac.sp.petcare.model.Produto;
import br.senac.sp.petcare.model.UserRole;
import br.senac.sp.petcare.model.Usuario;
import br.senac.sp.petcare.repository.CategoriaRepository;
import br.senac.sp.petcare.repository.ProdutoRepository;
import br.senac.sp.petcare.repository.UsuarioRepository;
import tools.jackson.databind.ObjectMapper;

// O robo do PEDIDO: "clica em Confirmar pedido" (revisao.js) com carrinhos diferentes
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
// Cracha de MENTIRINHA: o robo esta logado como o COMPRADOR "cliente@teste.com"
// (o mesmo e-mail do usuario que o @BeforeEach grava no banco de teste)
@WithMockUser(username = "cliente@teste.com", roles = "COMPRADOR")
class PedidoControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private CategoriaRepository categoriaRepository;

  @Autowired
  private ProdutoRepository produtoRepository;

  @Autowired
  private UsuarioRepository usuarioRepository;

  // O que o @BeforeEach prepara e os casos usam
  private Produto produto; // R$ 50,00 com estoque 5

  // Antes de CADA caso: uma categoria, um produto de R$ 50 com estoque 5 e o
  // comprador dono do cracha
  @BeforeEach
  void setUp() {
    Categoria categoria = new Categoria();
    categoria.setNome("Brinquedos");
    categoria = categoriaRepository.save(categoria);

    Produto p = new Produto();
    p.setNome("Bola de teste");
    p.setDescricao("Produto de teste");
    p.setPreco(new BigDecimal("50.00"));
    p.setEstoque(5);
    p.setImagem("images/produto2.png");
    p.setCategoria(categoria);
    produto = produtoRepository.save(p);

    usuarioRepository.save(
        new Usuario("Cliente Teste", "cliente@teste.com", "123456", UserRole.COMPRADOR));
  }

  // AJUDANTE: monta o envelope que o revisao.js vai mandar (1 item no carrinho)
  // (sem compradorId: quem compra vem do cracha)
  private String pedidoJson(Long produtoId, int quantidade) throws Exception {
    PedidoRequestDTO dto = new PedidoRequestDTO(
        "Rua das Flores, 100 - Centro - Sao Paulo - SP", "PIX",
        List.of(new ItemPedidoRequestDTO(produtoId, quantidade)));
    return objectMapper.writeValueAsString(dto);
  }

  // CASO 1: compra de 1 produto de R$ 50 -> 201, frete 15,90, total 65,90, preco
  // do banco, e o comprador e o DONO DO CRACHA
  @Test
  void deveCriarPedidoComFrete() throws Exception {
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(pedidoJson(produto.getId(), 1)))
        .andExpect(status().isCreated()) // 201
        .andExpect(jsonPath("$.numero").exists()) // PET-000...
        .andExpect(jsonPath("$.nomeComprador").value("Cliente Teste")) // veio do cracha
        .andExpect(jsonPath("$.itens[0].precoUnitario").value(50.0)) // preco do BANCO
        .andExpect(jsonPath("$.subtotal").value(50.0))
        .andExpect(jsonPath("$.frete").value(15.9)) // abaixo de R$ 200
        .andExpect(jsonPath("$.total").value(65.9));
  }

  // CASO 2: 4 x R$ 50 = R$ 200 -> frete gratis (regra do checkout.js: subtotal >=
  // 200 ? 0 : 15.90)
  @Test
  void deveDarFreteGratisAPartirDe200() throws Exception {
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(pedidoJson(produto.getId(), 4)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.subtotal").value(200.0))
        .andExpect(jsonPath("$.frete").value(0))
        .andExpect(jsonPath("$.total").value(200.0));
  }

  // CASO 3: compra 2 (estoque 5) -> a vitrine passa a mostrar estoque 3
  @Test
  void deveBaixarOEstoque() throws Exception {
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(pedidoJson(produto.getId(), 2)))
        .andExpect(status().isCreated());

    // Consulta o produto, como a vitrine produtos.html faria
    mockMvc.perform(get("/api/produtos/" + produto.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estoque").value(3));
  }

  // CASO 4: 6 unidades com estoque 5 -> 409 "Estoque insuficiente para ..."
  @Test
  void deveRetornar409SemEstoque() throws Exception {
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(pedidoJson(produto.getId(), 6)))
        .andExpect(status().isConflict()) // 409
        .andExpect(status().reason("Estoque insuficiente para Bola de teste"));
  }

  // CASO 5: produto que nao existe -> 404
  @Test
  void deveRetornar404ProdutoInexistente() throws Exception {
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(pedidoJson(99999L, 1)))
        .andExpect(status().isNotFound()); // 404
  }

  // CASO 6: carrinho VAZIO -> 400 (o @NotEmpty do envelope barra na porta)
  @Test
  void deveRetornar400CarrinhoVazio() throws Exception {
    PedidoRequestDTO dto = new PedidoRequestDTO(
        "Rua das Flores, 100", "PIX", List.of()); // lista vazia
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isBadRequest()); // 400
  }

  // CASO 7 (SEGURANCA): visitante SEM login tentando comprar -> 403
  // @WithAnonymousUser = o robo entra sem cracha
  @Test
  @WithAnonymousUser
  void deveRetornar403SemLogin() throws Exception {
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(pedidoJson(produto.getId(), 1)))
        .andExpect(status().isForbidden()); // 403
  }

  // CASO 8 (SEGURANCA): COMPRADOR tentando ver a lista de TODOS os pedidos
  // (a tabela do admin.html) -> 403: so o ADMIN pode
  @Test
  void deveRetornar403QuandoCompradorListaTodosOsPedidos() throws Exception {
    mockMvc.perform(get("/api/pedidos"))
        .andExpect(status().isForbidden()); // 403
  }

  // CASO 9 (BOLETO SIMULADO): pagou com boleto -> o back end devolve o codigo,
  // terminando com o total em centavos (R$ 65,90 -> ...00000000006590)
  @Test
  void deveGerarCodigoDoBoleto() throws Exception {
    PedidoRequestDTO dto = new PedidoRequestDTO(
        "Rua das Flores, 100 - Centro - Sao Paulo - SP", "Boleto Bancário",
        List.of(new ItemPedidoRequestDTO(produto.getId(), 1)));
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isCreated()) // 201
        .andExpect(jsonPath("$.codigoBoleto").value(org.hamcrest.Matchers.endsWith("00000000006590")));
  }

  // CASO 10: pagou com PIX -> sem codigo de boleto
  @Test
  void naoDeveGerarBoletoNoPix() throws Exception {
    mockMvc.perform(post("/api/pedidos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(pedidoJson(produto.getId(), 1)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.codigoBoleto").doesNotExist());
  }
}