package br.senac.sp.petcare.service;

// Lista: para devolver varios produtos de uma vez
import java.util.List;

// "Livros" do Spring: a etiqueta @Service e o erro com status HTTP
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// As pecas do nosso projeto com que o gerente trabalha
import br.senac.sp.petcare.dto.ProdutoRequestDTO;
import br.senac.sp.petcare.dto.ProdutoResponseDTO;
import br.senac.sp.petcare.model.Categoria;
import br.senac.sp.petcare.model.Produto;
import br.senac.sp.petcare.repository.CategoriaRepository;
import br.senac.sp.petcare.repository.ProdutoRepository;

// @Service = esta classe e o GERENTE do produto (as regras da loja ficam aqui)
@Service
public class ProdutoService {

  // DOIS arquivistas: o dos produtos e o das categorias
  // (o gerente precisa conferir se a categoria escolhida existe)
  private final ProdutoRepository produtoRepository;
  private final CategoriaRepository categoriaRepository;

  // Injecao de dependencia: o Spring cria os dois arquivistas e os entrega aqui
  public ProdutoService(ProdutoRepository produtoRepository,
      CategoriaRepository categoriaRepository) {
    this.produtoRepository = produtoRepository;
    this.categoriaRepository = categoriaRepository;
  }

  // AJUDANTE 1: troca a ficha (Produto) pelo envelope de saida (ResponseDTO).
  // Escrito uma vez so e usado em todos os metodos (sao 8 campos; repetir daria
  // erro).
  private ProdutoResponseDTO paraResponse(Produto p) {
    return new ProdutoResponseDTO(
        p.getId(),
        p.getNome(),
        p.getDescricao(),
        p.getPreco(),
        p.getEstoque(),
        p.getImagem(),
        p.getCategoria().getId(),
        p.getCategoria().getNome());
  }

  // AJUDANTE 2: acha a categoria pelo numero que veio do site.
  // Se nao existir: 400 (Bad Request) = o DADO do pedido veio errado.
  // (Nao e 404: o endereco /api/produtos existe; errada esta a categoria
  // escolhida.)
  private Categoria buscarCategoria(Long categoriaId) {
    return categoriaRepository.findById(categoriaId)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Categoria inexistente"));
  }

  // LISTAR: busca todas as fichas e troca cada uma por um envelope de saida
  // (a vitrine produtos.html mostra todos os cartoes)
  public List<ProdutoResponseDTO> listarTodos() {
    return produtoRepository.findAll()
        .stream()
        .map(p -> paraResponse(p))
        .toList();
  }

  // BUSCAR UM: se o id nao existir, responde 404 (Not Found)
  // (a tela produto-detalhe.html mostra um produto so)
  public ProdutoResponseDTO buscarPorId(Long id) {
    Produto p = produtoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    return paraResponse(p);
  }

  // CRIAR: confere a categoria, monta a ficha nova com o envelope e salva
  // (botao "Salvar" do admin.prod.html, produto novo)
  public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {
    Categoria c = buscarCategoria(dto.categoriaId()); // nao existe? 400

    Produto p = new Produto();
    p.setNome(dto.nome()); // no record se le com nome(), sem "get"
    p.setDescricao(dto.descricao());
    p.setPreco(dto.preco());
    p.setEstoque(dto.estoque());
    p.setImagem(dto.imagem());
    p.setCategoria(c);

    p = produtoRepository.save(p); // sem id, o save faz um INSERT; o banco cria o numero

    return paraResponse(p);
  }

  // ATUALIZAR: acha o produto (404), confere a categoria (400) e troca os dados
  // (botao "Salvar" do admin.prod.html, editando um produto que ja existe)
  public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
    Produto p = produtoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    Categoria c = buscarCategoria(dto.categoriaId()); // nao existe? 400

    p.setNome(dto.nome());
    p.setDescricao(dto.descricao());
    p.setPreco(dto.preco());
    p.setEstoque(dto.estoque());
    p.setImagem(dto.imagem());
    p.setCategoria(c);

    p = produtoRepository.save(p); // a ficha ja tem id, entao o save faz um UPDATE

    return paraResponse(p);
  }

  // APAGAR: se o id nao existir, responde 404; se existir, apaga
  // (botao "Excluir" do admin.prod.html)
  public void apagar(Long id) {
    if (!produtoRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    produtoRepository.deleteById(id);
  }

}
