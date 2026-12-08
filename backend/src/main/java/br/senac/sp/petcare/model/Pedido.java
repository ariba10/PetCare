package br.senac.sp.petcare.model;

// BigDecimal = dinheiro exato; LocalDateTime = dia e hora; List/ArrayList = a lista de itens
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// "Livros" do JPA que ligam a classe ao banco
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

// @Entity = a TABELA "pedido": os dados gerais do pedido que o revisao.js monta
@Entity
public class Pedido {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Numero que o cliente ve na confirmacao. Ex.: "PET-000001" (sai do id; nao
  // repete)
  @Column(unique = true)
  private String numero;

  // Dia e hora da compra (quem marca e o SERVIDOR, nao o navegador)
  private LocalDateTime dataHora;

  // MUITOS pedidos para UM comprador (o "Meus pedidos" de cada cliente)
  @ManyToOne
  @JoinColumn(name = "comprador_id", nullable = false)
  private Usuario comprador;

  // Endereco de entrega, ja montado em texto (o site junta rua, numero,
  // bairro...)
  private String endereco;

  // Forma de pagamento (so a descricao. Ex.: "Boleto Bancario", "PIX")
  private String formaPagamento;

  // Codigo do BOLETO SIMULADO (so quando o pagamento e boleto; nos outros,
  // vazio).
  // Resposta 6 do professor do PI: pagamento simulado, gerando o codigo do boleto
  private String codigoBoleto;

  // Dinheiro sempre em BigDecimal (centavos exatos)
  private BigDecimal subtotal;
  private BigDecimal frete;
  private BigDecimal total;

  // UM pedido tem MUITOS itens (os itens do carrinho: petcare_carrinho).
  // mappedBy = "pedido": quem guarda a ligacao no banco e o ItemPedido (coluna
  // pedido_id)
  // cascade = ALL: salvou o pedido, salva os itens junto (um save so grava tudo)
  @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
  private List<ItemPedido> itens = new ArrayList<>();

  // Construtor vazio: o JPA precisa dele para montar a ficha ao ler do banco
  public Pedido() {
  }

  // Poe um item do carrinho no pedido (no site: o "itens: carrinho" do
  // revisao.js).
  // Poe o item na lista E avisa o item de qual pedido ele e (senao o pedido_id
  // fica vazio)
  public void adicionarItem(ItemPedido item) {
    item.setPedido(this);
    itens.add(item);
  }

  // Getters (ler) e setters (escrever)
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getNumero() {
    return numero;
  }

  public void setNumero(String numero) {
    this.numero = numero;
  }

  public LocalDateTime getDataHora() {
    return dataHora;
  }

  public void setDataHora(LocalDateTime dataHora) {
    this.dataHora = dataHora;
  }

  public Usuario getComprador() {
    return comprador;
  }

  public void setComprador(Usuario comprador) {
    this.comprador = comprador;
  }

  public String getEndereco() {
    return endereco;
  }

  public void setEndereco(String endereco) {
    this.endereco = endereco;
  }

  public String getFormaPagamento() {
    return formaPagamento;
  }

  public void setFormaPagamento(String formaPagamento) {
    this.formaPagamento = formaPagamento;
  }

  public String getCodigoBoleto() {
    return codigoBoleto;
  }

  public void setCodigoBoleto(String codigoBoleto) {
    this.codigoBoleto = codigoBoleto;
  }

  public BigDecimal getSubtotal() {
    return subtotal;
  }

  public void setSubtotal(BigDecimal subtotal) {
    this.subtotal = subtotal;
  }

  public BigDecimal getFrete() {
    return frete;
  }

  public void setFrete(BigDecimal frete) {
    this.frete = frete;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public void setTotal(BigDecimal total) {
    this.total = total;
  }

  public List<ItemPedido> getItens() {
    return itens;
  }

}