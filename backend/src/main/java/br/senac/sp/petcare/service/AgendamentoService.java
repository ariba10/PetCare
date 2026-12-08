package br.senac.sp.petcare.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.senac.sp.petcare.dto.AgendamentoRequestDTO;
import br.senac.sp.petcare.dto.AgendamentoResponseDTO;
import br.senac.sp.petcare.model.Agendamento;
import br.senac.sp.petcare.repository.AgendamentoRepository;

// @Service = avisa ao Spring que esta classe é a camada de serviço/negócio (o gerente)
@Service
public class AgendamentoService {

    // Arquivista do gerente (injeção de dependência pelo construtor)
    private final AgendamentoRepository repository;

    public AgendamentoService(AgendamentoRepository repository) {
        this.repository = repository;
    }

    // LISTAR: busca todos os agendamentos do banco e converte para DTO de saída
    public List<AgendamentoResponseDTO> listarTodos() {
        return repository.findAll()
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    // BUSCAR POR ID: se não encontrar, responde 404 (Not Found)
    public AgendamentoResponseDTO buscarPorId(Long id) {
        Agendamento a = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return paraResponse(a);
    }

    // CRIAR: verifica a regra do 409 Conflict antes de salvar no banco
    public AgendamentoResponseDTO criar(AgendamentoRequestDTO dto) {
        if (repository.existsByServicoAndDataAndHora(dto.servico(), dto.data(), dto.hora())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horario ja ocupado para este servico");
        }

        Agendamento a = new Agendamento();
        a.setTutor(dto.tutor());
        a.setPet(dto.pet());
        a.setServico(dto.servico());
        a.setData(dto.data());
        a.setHora(dto.hora());

        a = repository.save(a);
        return paraResponse(a);
    }

    // ATUALIZAR: busca a ficha (404), atualiza os dados e salva novamente
    public AgendamentoResponseDTO atualizar(Long id, AgendamentoRequestDTO dto) {
        Agendamento a = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (repository.existsByServicoAndDataAndHoraAndIdNot(dto.servico(), dto.data(), dto.hora(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horario ja ocupado para este servico");
        }

        a.setTutor(dto.tutor());
        a.setPet(dto.pet());
        a.setServico(dto.servico());
        a.setData(dto.data());
        a.setHora(dto.hora());

        a = repository.save(a);
        return paraResponse(a);
    }

    // APAGAR: se o id não existir responde 404, senão exclui do banco
    public void apagar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        repository.deleteById(id);
    }

    // Método ajudante privado para converter a entidade Agendamento (@Entity) em DTO de resposta
    private AgendamentoResponseDTO paraResponse(Agendamento a) {
        return new AgendamentoResponseDTO(
                a.getId(),
                a.getTutor(),
                a.getPet(),
                a.getServico(),
                a.getData(),
                a.getHora()
        );
    }
}