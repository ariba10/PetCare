package br.senac.sp.petcare.model;

// "Livros" que o Spring Data (JPA) usa para ligar a classe ao banco.
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// @Entity = etiqueta que diz: "esta classe vira uma TABELA no banco (H2)"
@Entity
public class Categoria {

  // @Id = esta é a chave da ficha (o número que não repete)
  // @GeneratedValue = o banco numera sozinho: 1, 2, 3...
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Nome da categoria (vira uma coluna da tabela). Ex.: "Racao", "Brinquedos"
  private String nome;

  // Construtor vazio: o JPA precisa dele para montar a ficha ao ler do banco
  public Categoria() {
  }

  // Getters e setters: a "janela" para ler e para escrever em cada campo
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

}
