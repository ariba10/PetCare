package br.senac.sp.petcare.controller;

// Lista: para devolver varios produtos de uma vez
import java.util.List;

// "Livros" do Spring para atender pedidos da web
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// As pecas do nosso projeto: os dois envelopes e o gerente
import br.senac.sp.petcare.dto.ProdutoRequestDTO;
import br.senac.sp.petcare.dto.ProdutoResponseDTO;
import br.senac.sp.petcare.service.ProdutoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

// @SecurityRequirement = o cadeado no Swagger (manda o cracha do "Authorize")
// @RestController = esta classe atende pedidos da web e responde em JSON
// @RequestMapping = o comeco do endereco de todas as portas desta classe
@SecurityRequirement(name = "bearerToken")
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

  // O recepcionista so fala com o gerente, nunca com o arquivista
  private final ProdutoService service;

  public ProdutoController(ProdutoService service) {
    this.service = service;
  }

  // GET /api/produtos: a vitrine (produtos.html) carrega todos os cartoes
  @GetMapping
  public List<ProdutoResponseDTO> listarTodos() {
    return service.listarTodos();
  }

  // GET /api/produtos/1: a tela produto-detalhe.html mostra o produto 1
  // @PathVariable pega o numero que veio no endereco
  @GetMapping("/{id}")
  public ProdutoResponseDTO buscarPorId(@PathVariable Long id) {
    return service.buscarPorId(id);
  }

  // POST /api/produtos: "Salvar" de produto novo no admin.prod.html
  // @RequestBody le o JSON; @Valid confere as etiquetas do envelope (senao, 400)
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ProdutoResponseDTO criar(@RequestBody @Valid ProdutoRequestDTO dto) {
    return service.criar(dto);
  }

  // PUT /api/produtos/1: "Salvar" editando o produto 1
  @PutMapping("/{id}")
  public ProdutoResponseDTO atualizar(@PathVariable Long id,
      @RequestBody @Valid ProdutoRequestDTO dto) {
    return service.atualizar(id, dto);
  }

  // DELETE /api/produtos/1: "Excluir"; se der certo, responde 204, sem conteudo
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void apagar(@PathVariable Long id) {
    service.apagar(id);
  }

}
