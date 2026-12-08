package br.senac.sp.petcare.model;

// BigDecimal = "livro" do Java para DINHEIRO (conta exata de centavos)
import java.math.BigDecimal;

// "Livros" do JPA que ligam a classe ao banco (H2)
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

// @Entity = esta classe vira a TABELA "produto" no banco
@Entity
public class Produto {

  // Chave da ficha: o banco numera sozinho (1, 2, 3...)
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Nome do cartão do produto. Ex.: "Racao Premium para Caes"
  private String nome;

  // Texto curto embaixo do nome. Ex.: "Alimentacao completa e balanceada..."
  private String descricao;

  // Preco em BigDecimal: com Double, 0.1 + 0.2 da 0.30000000000000004 (erra
  // centavos)
  private BigDecimal preco;

  // Quantas unidades a loja tem guardadas
  private Integer estoque;

  // Caminho da foto no site. Ex.: "images/produto1.png"
  private String imagem;

  // MUITOS produtos para UMA categoria (varios produtos sao "Brinquedos")
  // @JoinColumn = na tabela produto, a coluna "categoria_id" guarda o numero da
  // categoria
  @ManyToOne
  @JoinColumn(name = "categoria_id")
  private Categoria categoria;

  // Construtor vazio: o JPA precisa dele para montar a ficha ao ler do banco
  public Produto() {
  }

  // Getters (ler) e setters (escrever): a "chave" de cada gaveta
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public String getDescricao() {
    return descricao;
  }

  public void setDescricao(String descricao) {
    this.descricao = descricao;
  }

  public BigDecimal getPreco() {
    return preco;
  }

  public void setPreco(BigDecimal preco) {
    this.preco = preco;
  }

  public Integer getEstoque() {
    return estoque;
  }

  public void setEstoque(Integer estoque) {
    this.estoque = estoque;
  }

  public String getImagem() {
    return imagem;
  }

  public void setImagem(String imagem) {
    this.imagem = imagem;
  }

  public Categoria getCategoria() {
    return categoria;
  }

  public void setCategoria(Categoria categoria) {
    this.categoria = categoria;
  }

}
