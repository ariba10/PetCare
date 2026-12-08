package br.senac.sp.petcare.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// @Entity = avisa ao banco de dados (H2) que esta classe vira uma TABELA chamada agendamento
@Entity
public class Agendamento {

    // @Id = chave primaria da ficha (o numero unico de identificacao)
    // @GeneratedValue = o banco gera os numeros sequenciais sozinho (1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome do tutor/dono do pet (obrigatorio no banco)
    @Column(nullable = false)
    private String tutor;

    // Nome do pet (obrigatorio no banco)
    @Column(nullable = false)
    private String pet;

    // Servico agendado, ex.: "Banho e Tosa" (obrigatorio no banco)
    @Column(nullable = false)
    private String servico;

    // Data do agendamento (obrigatorio no banco)
    @Column(nullable = false)
    private LocalDate data;

    // Horario do agendamento (obrigatorio no banco)
    @Column(nullable = false)
    private LocalTime hora;

    // Construtor vazio obrigatorio para o JPA montar a ficha ao ler do banco
    public Agendamento() {
    }

    // Getters e Setters: as "janelas" para ler e alterar cada campo da ficha

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTutor() {
        return tutor;
    }

    public void setTutor(String tutor) {
        this.tutor = tutor;
    }

    public String getPet() {
        return pet;
    }

    public void setPet(String pet) {
        this.pet = pet;
    }

    public String getServico() {
        return servico;
    }

    public void setServico(String servico) {
        this.servico = servico;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
}

