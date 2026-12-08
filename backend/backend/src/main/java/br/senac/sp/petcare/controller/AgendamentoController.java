package br.senac.sp.petcare.controller;

import java.util.List;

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

import br.senac.sp.petcare.dto.AgendamentoRequestDTO;
import br.senac.sp.petcare.dto.AgendamentoResponseDTO;
import br.senac.sp.petcare.service.AgendamentoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

// @SecurityRequirement = o cadeado no Swagger (manda o cracha do "Authorize")
// @RestController = avisa ao Spring que esta classe atende pedidos HTTP da web e responde em JSON
// @RequestMapping = define o endereço base da API para a rota de agendamentos
@SecurityRequirement(name = "bearerToken")
@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    // O recepcionista só conversa com o gerente (Service), injeção via construtor
    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    // GET /api/agendamentos: o site consulta a lista de agendamentos
    @GetMapping
    public List<AgendamentoResponseDTO> listarTodos() {
        return service.listarTodos();
    }

    // GET /api/agendamentos/1: busca um agendamento específico pelo id
    @GetMapping("/{id}")
    public AgendamentoResponseDTO buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // POST /api/agendamentos: envia um novo agendamento com validação (@Valid) e
    // responde HTTP 201 Created
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponseDTO criar(@RequestBody @Valid AgendamentoRequestDTO dto) {
        return service.criar(dto);
    }

    // PUT /api/agendamentos/1: altera os dados do agendamento existente com o id
    // informado
    @PutMapping("/{id}")
    public AgendamentoResponseDTO atualizar(@PathVariable Long id, @RequestBody @Valid AgendamentoRequestDTO dto) {
        return service.atualizar(id, dto);
    }

    // DELETE /api/agendamentos/1: exclui o agendamento e responde HTTP 204 No
    // Content
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@PathVariable Long id) {
        service.apagar(id);
    }
}
