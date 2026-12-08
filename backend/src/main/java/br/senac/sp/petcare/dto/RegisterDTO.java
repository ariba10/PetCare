package br.senac.sp.petcare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Envelope do CADASTRO (a tela "Criar Conta" do auth/login.html): POST /auth/register
//
// SEM o campo "role", de proposito: o proprio tutorial 11 avisa (OWASP, "Mass Assignment")
// que, em producao, o cadastro publico nunca recebe o perfil no JSON, senao
// qualquer um se cadastraria como ADMIN. No PetCare, todo cadastro nasce COMPRADOR.
public record RegisterDTO(

    // Nome que o site mostra no cabecalho ("Ola, Fulano")
    @NotBlank String nome,

    // O login e o e-mail: @Email confere o formato (tem @, tem dominio...)
    @NotBlank @Email String login,

    // Senha com pelo menos 3 letras (a mesma regra do auth/script.js do site)
    @NotBlank @Size(min = 3) String senha) {
}
