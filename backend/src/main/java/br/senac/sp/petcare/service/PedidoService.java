package br.senac.sp.petcare.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.senac.sp.petcare.dto.ItemPedidoRequestDTO;
import br.senac.sp.petcare.dto.ItemPedidoResponseDTO;
import br.senac.sp.petcare.dto.PedidoRequestDTO;
import br.senac.sp.petcare.dto.PedidoResponseDTO;
import br.senac.sp.petcare.model.ItemPedido;
import br.senac.sp.petcare.model.Pedido;
import br.senac.sp.petcare.model.Produto;
import br.senac.sp.petcare.model.Usuario;
import br.senac.sp.petcare.repository.PedidoRepository;
import br.senac.sp.petcare.repository.ProdutoRepository;
import br.senac.sp.petcare.repository.UsuarioRepository;

// @Service = o gerente do PEDIDO: faz o que o confirmarPedido() do revisao.js faz hoje
// no navegador, mas com o preco do banco, conferindo o estoque e gravando no banco
@Service
public class PedidoService {

  // REGRA DO FRETE (a mesma do checkout.js linha 32 e do carrinho.html linha 91):
  // R$ 15,90; gratis a partir de R$ 200 em produtos.
  // static final = valor FIXO, que nao muda durante o programa
  private static final BigDecimal FRETE = new BigDecimal("15.90");
  private static final BigDecimal FRETE_GRATIS_A_PARTIR_DE = new BigDecimal("200.00");

  // Os 3 arquivistas: pedidos, produtos (preco e estoque) e usuarios (o
  // comprador)
  private final PedidoRepository pedidoRepository;
  private final ProdutoRepository produtoRepository;
  private final UsuarioRepository usuarioRepository;

  public PedidoService(PedidoRepository pedidoRepository,
      ProdutoRepository produtoRepository,
      UsuarioRepository usuarioRepository) {
    this.pedidoRepository = pedidoRepository;
    this.produtoRepository = produtoRepository;
    this.usuarioRepository = usuarioRepository;
  }

  // AJUDANTE: monta o envelope de saida (o que o confirmacao.html e o admin.html
  // leem)
  private PedidoResponseDTO paraResponse(Pedido p) {
    // cada item do pedido vira um envelope de item (nome, quantidade, preco,
    // subtotal)
    List<ItemPedidoResponseDTO> itens = p.getItens().stream()
        .map(i -> new ItemPedidoResponseDTO(
            i.getProduto().getId(),
            i.getProduto().getNome(),
            i.getQuantidade(),
            i.getPrecoUnitario(),
            i.getSubtotal()))
        .toList();

    return new PedidoResponseDTO(p.getId(), p.getNumero(), p.getDataHora(),
        p.getComprador().getNome(), p.getEndereco(), p.getFormaPagamento(),
        p.getCodigoBoleto(), itens, p.getSubtotal(), p.getFrete(), p.getTotal());
  }

  // CRIAR: o botao "Confirmar pedido" (hoje, o confirmarPedido() do revisao.js).
  // @Transactional = TUDO OU NADA: se qualquer item falhar (404 ou 409),
  // nada e gravado e o estoque de nenhum produto muda.
  @Transactional
  public PedidoResponseDTO criar(PedidoRequestDTO dto, String loginComprador) {

    // 1. Quem esta comprando: o DONO DO CRACHA (o e-mail vem do token, pelo
    // controller). O "(Usuario)" e um cast: o findByLogin devolve UserDetails
    Usuario comprador = (Usuario) usuarioRepository.findByLogin(loginComprador)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Comprador inexistente"));

    Pedido pedido = new Pedido();
    pedido.setComprador(comprador);
    pedido.setEndereco(dto.endereco());
    pedido.setFormaPagamento(dto.formaPagamento());
    pedido.setDataHora(LocalDateTime.now()); // a hora e a do SERVIDOR, nao a do navegador

    BigDecimal subtotal = BigDecimal.ZERO; // comeca em zero, como o reduce do revisao.js

    // 2. Cada item do carrinho (petcare_carrinho)
    for (ItemPedidoRequestDTO itemDto : dto.itens()) {

      Produto produto = produtoRepository.findById(itemDto.produtoId())
          .orElseThrow(() -> new ResponseStatusException(
              HttpStatus.NOT_FOUND, "Produto nao encontrado: " + itemDto.produtoId()));

      // 3. Tem estoque? Se nao: 409 (Conflict = "o pedido conflita com o estoque")
      if (produto.getEstoque() < itemDto.quantidade()) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "Estoque insuficiente para " + produto.getNome());
      }

      // 4. O preco vem DO BANCO (produto.getPreco()); o do navegador nem chega aqui
      ItemPedido item = new ItemPedido(produto, itemDto.quantidade(), produto.getPreco());
      pedido.adicionarItem(item);
      subtotal = subtotal.add(item.getSubtotal()); // com BigDecimal: .add(), nao +

      // 6. Baixa o estoque (o JPA grava a mudanca sozinho no fim da transacao)
      produto.setEstoque(produto.getEstoque() - itemDto.quantidade());
    }

    // 5. Frete: a regra do checkout.js (subtotal >= 200 ? 0 : 15.90)
    BigDecimal frete = FRETE;
    if (subtotal.compareTo(FRETE_GRATIS_A_PARTIR_DE) >= 0) { // compareTo >= 0 quer dizer ">= 200"
      frete = BigDecimal.ZERO;
    }
    pedido.setSubtotal(subtotal);
    pedido.setFrete(frete);
    pedido.setTotal(subtotal.add(frete));

    // 7. Grava o pedido e os itens juntos (cascade); o numero sai do id: PET-000001
    pedido = pedidoRepository.save(pedido);
    pedido.setNumero(String.format("PET-%06d", pedido.getId()));

    // 8. Pagou com BOLETO? O back end gera o codigo (simulado) e grava no pedido
    String forma = pedido.getFormaPagamento();
    if (forma != null && forma.toLowerCase().contains("boleto")) {
      pedido.setCodigoBoleto(gerarCodigoBoleto(pedido));
    }

    return paraResponse(pedido);
  }

  // AJUDANTE: CODIGO DE BOLETO SIMULADO (resposta 6 do professor do PI).
  // Parece a "linha digitavel" de um boleto: banco ficticio 999 + o id do pedido
  // + o valor total em centavos. Muda a cada pedido; ninguem consegue pagar com
  // ele.
  // Ex.: pedido 68 de R$ 95,80 -> 99990.00000 00000.000068 00000.000000 1
  // 00000000009580
  private String gerarCodigoBoleto(Pedido p) {
    long centavos = p.getTotal().movePointRight(2).longValue(); // R$ 95,80 -> 9580
    return String.format("99990.00000 00000.%06d 00000.000000 1 %014d", p.getId(), centavos);
  }

  // LISTAR: a tabela de pedidos do admin.html (hoje ela le o petcare_pedidos do
  // navegador)
  // readOnly = true: "so leitura" (e mantem o banco aberto enquanto monta os
  // itens)
  @Transactional(readOnly = true)
  public List<PedidoResponseDTO> listarTodos() {
    return pedidoRepository.findAll()
        .stream()
        .map(p -> paraResponse(p))
        .toList();
  }

  // BUSCAR UM: um pedido so (ex.: o confirmacao.html mostrar o pedido
  // recem-feito)
  @Transactional(readOnly = true)
  public PedidoResponseDTO buscarPorId(Long id) {
    Pedido p = pedidoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    return paraResponse(p);
  }

  // APAGAR: o botao de excluir pedido do admin.html (os itens vao junto: cascade)
  @Transactional
  public void apagar(Long id) {
    if (!pedidoRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    pedidoRepository.deleteById(id);
  }

}