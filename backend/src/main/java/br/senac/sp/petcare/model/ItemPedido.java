package br.senac.sp.petcare.model;

// BigDecimal = dinheiro exato
import java.math.BigDecimal;

// "Livros" do JPA que ligam a classe ao banco
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

// @Entity = a TABELA "item_pedido": cada item do carrinho (petcare_carrinho) que virou compra
@Entity
public class ItemPedido {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // MUITOS itens para UM pedido: a coluna pedido_id diz de qual pedido o item e
  @ManyToOne
  @JoinColumn(name = "pedido_id", nullable = false)
  private Pedido pedido;

  // MUITOS itens para UM produto (no carrinho do site: o "id" do item)
  @ManyToOne
  @JoinColumn(name = "produto_id", nullable = false)
  private Produto produto;

  // Quantidade (no carrinho do site: o "qtd" do item)
  private Integer quantidade;

  // Preco do DIA, copiado do BANCO (nao do navegador): se o preco mudar depois,
  // este pedido continua com o preco da compra
  private BigDecimal precoUnitario;

  // Construtor vazio: o JPA precisa dele
  public ItemPedido() {
  }

  // Construtor "atalho": o gerente (PedidoService) usa para montar cada item
  public ItemPedido(Produto produto, Integer quantidade, BigDecimal precoUnitario) {
    this.produto = produto;
    this.quantidade = quantidade;
    this.precoUnitario = precoUnitario;
  }

  // Subtotal do item = preco x quantidade (a mesma conta do revisao.js: preco *
  // qtd)
  public BigDecimal getSubtotal() {
    return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
  }

  // Getters e setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Pedido getPedido() {
    return pedido;
  }

  public void setPedido(Pedido pedido) {
    this.pedido = pedido;
  }

  public Produto getProduto() {
    return produto;
  }

  public void setProduto(Produto produto) {
    this.produto = produto;
  }

  public Integer getQuantidade() {
    return quantidade;
  }

  public void setQuantidade(Integer quantidade) {
    this.quantidade = quantidade;
  }

  public BigDecimal getPrecoUnitario() {
    return precoUnitario;
  }

  public void setPrecoUnitario(BigDecimal precoUnitario) {
    this.precoUnitario = precoUnitario;
  }

}
