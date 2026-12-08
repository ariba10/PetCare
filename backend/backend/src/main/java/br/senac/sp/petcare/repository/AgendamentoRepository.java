package br.senac.sp.petcare.repository;

// LocalDate (dia) e LocalTime (hora): os tipos da data e da hora do agendamento
import java.time.LocalDate;
import java.time.LocalTime;

// "Livro" do Spring Data com as buscas prontas (salvar, listar, achar, apagar)
import org.springframework.data.jpa.repository.JpaRepository;

// A ficha com que este arquivista trabalha
import br.senac.sp.petcare.model.Agendamento;

// O "arquivista" do Agendamento: o Spring escreve o resto sozinho.
// JpaRepository<Agendamento, Long> = guarda fichas de Agendamento, com id do tipo Long
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Pergunta pronta pelo nome: ja existe agendamento com este servico, data e
    // hora?
    // (usada pelo Service para responder 409 "Horario ja ocupado para este
    // servico")
    boolean existsByServicoAndDataAndHora(String servico, LocalDate data, LocalTime hora);

    boolean existsByServicoAndDataAndHoraAndIdNot(String servico, LocalDate data, LocalTime hora, Long id);

}
