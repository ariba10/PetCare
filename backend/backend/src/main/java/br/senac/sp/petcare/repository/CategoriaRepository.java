package br.senac.sp.petcare.repository;

// "Livro" do Spring Data com as buscas prontas (salvar, listar, achar, apagar)
import org.springframework.data.jpa.repository.JpaRepository;

// A ficha com que este arquivista trabalha
import br.senac.sp.petcare.model.Categoria;

// interface = só o "contrato" do arquivista; o Spring escreve o resto sozinho.
// JpaRepository<Categoria, Long>:
//   Categoria = qual ficha ele guarda
//   Long      = o tipo do número (id) dessa ficha
// Sem escrever mais nada, já temos: findAll() (listar todas), findById(id) (achar uma),
// save(categoria) (guardar), deleteById(id) (apagar)
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

}
