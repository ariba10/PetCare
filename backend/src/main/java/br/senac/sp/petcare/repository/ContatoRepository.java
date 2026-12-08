package br.senac.sp.petcare.repository;

// "Livro" do Spring Data com as buscas prontas (salvar, listar, achar, apagar)
import org.springframework.data.jpa.repository.JpaRepository;

// A ficha com que este arquivista trabalha
import br.senac.sp.petcare.model.Contato;

// O "arquivista" do Contato: e uma INTERFACE (nao uma classe) e o Spring escreve o resto sozinho.
// JpaRepository<Contato, Long> = guarda fichas de Contato, com id do tipo Long
public interface ContatoRepository extends JpaRepository<Contato, Long> {
}