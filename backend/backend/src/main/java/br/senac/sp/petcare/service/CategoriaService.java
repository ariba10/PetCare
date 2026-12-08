package br.senac.sp.petcare.service;

// Lista: para devolver várias categorias de uma vez
import java.util.List;

// "Livros" do Spring: a etiqueta @Service e o erro com status HTTP
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// As peças do nosso projeto com que o gerente trabalha
import br.senac.sp.petcare.dto.CategoriaRequestDTO;
import br.senac.sp.petcare.dto.CategoriaResponseDTO;
import br.senac.sp.petcare.model.Categoria;
import br.senac.sp.petcare.repository.CategoriaRepository;
import br.senac.sp.petcare.repository.ProdutoRepository;

// @Service = avisa ao Spring: "esta classe é a camada de serviço (o gerente)"
@Service
public class CategoriaService {

  // O arquivista das categorias. final = recebido uma vez e nunca trocado
  private final CategoriaRepository repository;

  // O arquivista dos produtos: o gerente pergunta a ele se ainda existe
  // produto numa categoria antes de apagá-la (regra do 409)
  private final ProdutoRepository produtoRepository;

  // Injeção de dependência: o Spring cria os DOIS arquivistas e entrega aqui,
  // prontos
  public CategoriaService(CategoriaRepository repository, ProdutoRepository produtoRepository) {
    this.repository = repository;
    this.produtoRepository = produtoRepository;
  }

  // LISTAR: busca todas as fichas e troca cada uma por um envelope de saída
  public List<CategoriaResponseDTO> listarTodos() {
    return repository.findAll()
        .stream()
        .map(c -> new CategoriaResponseDTO(c.getId(), c.getNome()))
        .toList();
  }

  // BUSCAR UMA: se o id não existir, responde 404 (Not Found)
  public CategoriaResponseDTO buscarPorId(Long id) {
    Categoria c = repository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    return new CategoriaResponseDTO(c.getId(), c.getNome());
  }

  // CRIAR: passa do envelope de entrada para a ficha, salva e devolve o envelope
  // de saída
  public CategoriaResponseDTO criar(CategoriaRequestDTO dto) {
    Categoria c = new Categoria();
    c.setNome(dto.nome()); // no record se lê com nome(), sem "get"

    c = repository.save(c); // sem id, o save faz um INSERT; o banco cria o número

    return new CategoriaResponseDTO(c.getId(), c.getNome());
  }

  // ATUALIZAR: acha a ficha, troca o nome e salva
  public CategoriaResponseDTO atualizar(Long id, CategoriaRequestDTO dto) {
    Categoria c = repository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    c.setNome(dto.nome());

    c = repository.save(c); // a ficha já tem id, então o save faz um UPDATE

    return new CategoriaResponseDTO(c.getId(), c.getNome());
  }

  // APAGAR: 3 casos
  // 1) a categoria não existe -> 404 (Not Found)
  // 2) ainda tem produto nessa categoria -> 409 (Conflict) "Categoria possui
  // produtos"
  // (antes, o banco recusava sozinho e o Spring devolvia um 500 sem explicação)
  // 3) existe e está vazia -> apaga (o controller responde 204)
  public void apagar(Long id) {
    if (!repository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    if (produtoRepository.existsByCategoriaId(id)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Categoria possui produtos");
    }
    repository.deleteById(id);
  }

}
