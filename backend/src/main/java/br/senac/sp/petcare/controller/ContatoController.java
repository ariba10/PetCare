package br.senac.sp.petcare.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.senac.sp.petcare.dto.ContatoRequestDTO;
import br.senac.sp.petcare.dto.ContatoResponseDTO;
import br.senac.sp.petcare.service.ContatoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

// @SecurityRequirement = o cadeado no Swagger (manda o cracha do "Authorize")
// @RestController = esta classe atende pedidos HTTP e responde em JSON
// @RequestMapping = endereco base: /api/contatos
// Portaria (SecurityConfigurations): POST livre (qualquer visitante manda mensagem);
// GET e DELETE so ADMIN (so a loja le e apaga as mensagens)
@SecurityRequirement(name = "bearerToken")
@RestController
@RequestMapping("/api/contatos")
public class ContatoController {

  // O recepcionista so conversa com o gerente (Service), injecao pelo construtor
  private final ContatoService service;

  public ContatoController(ContatoService service) {
    this.service = service;
  }

  // GET /api/contatos: lista todas as mensagens (so ADMIN)
  @GetMapping
  public List<ContatoResponseDTO> listarTodos() {
    return service.listarTodos();
  }

  // GET /api/contatos/1: uma mensagem pelo id (so ADMIN; 404 se nao existir)
  @GetMapping("/{id}")
  public ContatoResponseDTO buscarPorId(@PathVariable Long id) {
    return service.buscarPorId(id);
  }

  // POST /api/contatos: o formulario "Fale conosco" manda a mensagem (livre)
  // @Valid confere o envelope (400 se faltar algo) e responde 201 Created
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ContatoResponseDTO criar(@RequestBody @Valid ContatoRequestDTO dto) {
    return service.criar(dto);
  }

  // DELETE /api/contatos/1: apaga a mensagem (so ADMIN) e responde 204 No Content
  // (sem PUT: mensagem enviada nao se edita)
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void apagar(@PathVariable Long id) {
    service.apagar(id);
  }
}