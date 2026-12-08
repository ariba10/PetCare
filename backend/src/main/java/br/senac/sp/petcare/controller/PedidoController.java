package br.senac.sp.petcare.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.senac.sp.petcare.dto.PedidoRequestDTO;
import br.senac.sp.petcare.dto.PedidoResponseDTO;
import br.senac.sp.petcare.service.PedidoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

// As portas do PEDIDO que o site vai usar (revisao.js, confirmacao.html, admin.html)
// @SecurityRequirement = o cadeado no Swagger (manda o cracha do "Authorize")
@SecurityRequirement(name = "bearerToken")
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

  private final PedidoService service;

  public PedidoController(PedidoService service) {
    this.service = service;
  }

  // POST /api/pedidos: o botao "Confirmar pedido" do revisao.js -> 201
  // @Valid confere o envelope: endereco, pagamento, lista nao vazia, cada item
  // (senao, 400)
  // Authentication = o cracha que a catraca (SecurityFilter) conferiu;
  // autenticacao.getName() = o e-mail de quem esta logado
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PedidoResponseDTO criar(@RequestBody @Valid PedidoRequestDTO dto,
      Authentication autenticacao) {
    return service.criar(dto, autenticacao.getName());
  }

  // GET /api/pedidos: a tabela de pedidos do admin.html
  @GetMapping
  public List<PedidoResponseDTO> listarTodos() {
    return service.listarTodos();
  }

  // GET /api/pedidos/1: um pedido so
  @GetMapping("/{id}")
  public PedidoResponseDTO buscarPorId(@PathVariable Long id) {
    return service.buscarPorId(id);
  }

  // DELETE /api/pedidos/1: o botao de excluir pedido do admin.html -> 204
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void apagar(@PathVariable Long id) {
    service.apagar(id);
  }

}
