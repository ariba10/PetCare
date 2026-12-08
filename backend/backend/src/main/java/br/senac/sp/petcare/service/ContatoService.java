package br.senac.sp.petcare.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.senac.sp.petcare.dto.ContatoRequestDTO;
import br.senac.sp.petcare.dto.ContatoResponseDTO;
import br.senac.sp.petcare.model.Contato;
import br.senac.sp.petcare.repository.ContatoRepository;

// @Service = avisa ao Spring que esta classe e a camada de servico/negocio (o gerente)
@Service
public class ContatoService {

  // Arquivista do gerente (injecao de dependencia pelo construtor)
  private final ContatoRepository repository;

  public ContatoService(ContatoRepository repository) {
    this.repository = repository;
  }

  // LISTAR: todas as mensagens do banco, convertidas para o envelope de saida
  public List<ContatoResponseDTO> listarTodos() {
    return repository.findAll()
        .stream()
        .map(this::paraResponse)
        .toList();
  }

  // BUSCAR POR ID: se nao encontrar, responde 404 (Not Found)
  public ContatoResponseDTO buscarPorId(Long id) {
    Contato c = repository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    return paraResponse(c);
  }

  // CRIAR: copia o envelope para a ficha, carimba a hora de chegada e salva
  public ContatoResponseDTO criar(ContatoRequestDTO dto) {
    Contato c = new Contato();
    c.setNome(dto.nome());
    c.setEmail(dto.email());
    c.setMensagem(dto.mensagem());
    c.setDataHora(LocalDateTime.now()); // quem marca a hora e o servidor, nao o site

    c = repository.save(c);
    return paraResponse(c);
  }

  // APAGAR: se o id nao existir responde 404, senao exclui do banco
  // (nao existe ATUALIZAR: mensagem enviada nao se edita)
  public void apagar(Long id) {
    if (!repository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    repository.deleteById(id);
  }

  // Ajudante: converte a ficha (@Entity) no envelope de saida (ResponseDTO)
  private ContatoResponseDTO paraResponse(Contato c) {
    return new ContatoResponseDTO(
        c.getId(),
        c.getNome(),
        c.getEmail(),
        c.getMensagem(),
        c.getDataHora());
  }
}
