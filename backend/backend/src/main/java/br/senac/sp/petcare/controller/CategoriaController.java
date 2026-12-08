package br.senac.sp.petcare.controller;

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

import br.senac.sp.petcare.dto.CategoriaRequestDTO;
import br.senac.sp.petcare.dto.CategoriaResponseDTO;
import br.senac.sp.petcare.service.CategoriaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

// @SecurityRequirement = o cadeado no Swagger (manda o cracha do "Authorize")
// @RestController = esta classe atende pedidos da web e responde em JSON
// @RequestMapping = o começo do endereço de todas as portas desta classe
@SecurityRequirement(name = "bearerToken")
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

  // O recepcionista só fala com o gerente, nunca com o arquivista
  private final CategoriaService service;

  public CategoriaController(CategoriaService service) {
    this.service = service;
  }

  // GET /api/categorias: o site carrega a lista
  @GetMapping
  public List<CategoriaResponseDTO> listarTodos() {
    return service.listarTodos();
  }

  // GET /api/categorias/1: @PathVariable pega o número que veio no endereço
  @GetMapping("/{id}")
  public CategoriaResponseDTO buscarPorId(@PathVariable Long id) {
    return service.buscarPorId(id);
  }

  // POST /api/categorias: @RequestBody lê o JSON; @Valid confere as regras do
  // envelope
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CategoriaResponseDTO criar(@RequestBody @Valid CategoriaRequestDTO dto) {
    return service.criar(dto);
  }

  // PUT /api/categorias/1: troca os dados da categoria 1
  @PutMapping("/{id}")
  public CategoriaResponseDTO atualizar(@PathVariable Long id, @RequestBody @Valid CategoriaRequestDTO dto) {
    return service.atualizar(id, dto);
  }

  // DELETE /api/categorias/1: se der certo, responde 204, sem conteúdo
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void apagar(@PathVariable Long id) {
    service.apagar(id);
  }

}
