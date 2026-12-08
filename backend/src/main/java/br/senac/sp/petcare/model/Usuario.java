package br.senac.sp.petcare.model;

// "Livros" do Java para listas
import java.util.Collection;
import java.util.List;

// "Livros" do Spring Security: o cracha (GrantedAuthority) e o contrato UserDetails
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

// "Livros" do JPA que ligam a classe ao banco (H2)
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// @Entity = esta classe vira a TABELA "usuario" no banco
// implements UserDetails = "contrato" com o Spring Security (tutorial 11, Passo 5):
// assim o porteiro do Spring sabe ler o login, a senha e os crachas desta ficha
@Entity
public class Usuario implements UserDetails {

  // Chave da ficha: o banco numera sozinho (1, 2, 3...)
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Nome que o site mostra ("Ola, Fulano")
  private String nome;

  // O login e o E-MAIL da pessoa.
  // unique = true -> nao pode haver dois cadastros com o mesmo e-mail
  // nullable = false -> obrigatorio no BANCO (validacao "no banco")
  @Column(unique = true, nullable = false)
  private String login;

  // Senha CRIPTOGRAFADA com BCrypt (no banco aparece como $2a$10$...)
  @Column(nullable = false)
  private String senha;

  // O perfil: ADMIN, VENDEDOR ou COMPRADOR
  // EnumType.STRING -> grava a PALAVRA ("ADMIN") no banco, e nao um numero
  @Enumerated(EnumType.STRING)
  private UserRole role;

  // Construtor vazio: o JPA precisa dele para montar a ficha ao ler do banco
  public Usuario() {
  }

  // Construtor "atalho": preenche a ficha inteira de uma vez
  // (o DataLoader e o cadastro usam)
  public Usuario(String nome, String login, String senha, UserRole role) {
    this.nome = nome;
    this.login = login;
    this.senha = senha;
    this.role = role;
  }

  // OS CRACHAS de cada perfil (a mesma ideia do professor, em que o ADMIN ganha
  // 2).
  // No PI sao 3 perfis, em "cascata":
  // ADMIN -> ROLE_ADMIN + ROLE_VENDEDOR + ROLE_COMPRADOR (pode tudo)
  // VENDEDOR -> ROLE_VENDEDOR + ROLE_COMPRADOR (vendedor tambem compra)
  // COMPRADOR -> so ROLE_COMPRADOR
  // Assim, a regra "so VENDEDOR cria produto" deixa o ADMIN passar tambem.
  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    if (this.role == UserRole.ADMIN) {
      return List.of(
          new SimpleGrantedAuthority("ROLE_ADMIN"),
          new SimpleGrantedAuthority("ROLE_VENDEDOR"),
          new SimpleGrantedAuthority("ROLE_COMPRADOR"));
    }
    if (this.role == UserRole.VENDEDOR) {
      return List.of(
          new SimpleGrantedAuthority("ROLE_VENDEDOR"),
          new SimpleGrantedAuthority("ROLE_COMPRADOR"));
    }
    return List.of(new SimpleGrantedAuthority("ROLE_COMPRADOR"));
  }

  // O porteiro pergunta "qual e a senha?" -> devolvemos a senha (criptografada)
  @Override
  public String getPassword() {
    return senha;
  }

  // O porteiro pergunta "qual e o login?" -> devolvemos o e-mail
  @Override
  public String getUsername() {
    return login;
  }

  // Nota do professor: a partir do Spring Security 6, os metodos
  // isAccountNonExpired, isAccountNonLocked, isCredentialsNonExpired e isEnabled
  // ja respondem "true" sozinhos (nao precisa escrever).

  // Getters (ler) e setters (escrever)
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

  public String getLogin() {
    return login;
  }

  public void setLogin(String login) {
    this.login = login;
  }

  public String getSenha() {
    return senha;
  }

  public void setSenha(String senha) {
    this.senha = senha;
  }

  public UserRole getRole() {
    return role;
  }

  public void setRole(UserRole role) {
    this.role = role;
  }

}
