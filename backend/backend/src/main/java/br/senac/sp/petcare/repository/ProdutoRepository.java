package br.senac.sp.petcare.repository;

// "Livro" do Spring Data com as buscas prontas (salvar, listar, achar, apagar)
import org.springframework.data.jpa.repository.JpaRepository;

// A ficha com que este arquivista trabalha
import br.senac.sp.petcare.model.Produto;

// interface = só o "contrato" do arquivista; o Spring escreve o resto sozinho.
// JpaRepository<Produto, Long>:
//   Produto = qual ficha ele guarda
//   Long    = o tipo do numero (id) dessa ficha
// Sem escrever mais nada, ja temos: findAll(), findById(id), save(produto), deleteById(id)
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

  // Pergunta pronta PELO NOME do metodo (o Spring le o nome e monta o SQL
  // sozinho):
  // exists = "existe?" · By = "pelo" · CategoriaId = "id da categoria do produto"
  // -> "existe algum produto cuja categoria tem este id?" -> responde true ou
  // false.
  // Quem usa: o CategoriaService, antes de apagar uma categoria (regra do 409).
  boolean existsByCategoriaId(Long categoriaId);

}
