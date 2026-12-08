package br.senac.sp.petcare.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// @Entity = avisa ao banco de dados (H2) que esta classe vira uma TABELA chamada contato
// (cada mensagem do formulario "Fale conosco" da pagina inicial vira uma linha)
@Entity
public class Contato {

    // @Id = chave primaria (o numero unico da mensagem)
    // @GeneratedValue = o banco gera os numeros sozinho (1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome de quem escreveu (obrigatorio no banco)
    @Column(nullable = false)
    private String nome;

    // E-mail para a loja responder (obrigatorio no banco)
    @Column(nullable = false)
    private String email;

    // O texto da mensagem: ate 1000 letras (sem o length, o banco aceitaria so 255)
    @Column(nullable = false, length = 1000)
    private String mensagem;

    // Dia e hora em que a mensagem chegou: quem preenche e o SERVIDOR (o Service), nao o site
    @Column(nullable = false)
    private LocalDateTime dataHora;

    // Construtor vazio obrigatorio para o JPA montar a ficha ao ler do banco
    public Contato() {
    }

    // Getters e Setters: as "janelas" para ler e alterar cada campo da ficha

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}