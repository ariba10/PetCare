package br.senac.sp.petcare.dto;

import jakarta.validation.constraints.NotBlank;

// Envelope do LOGIN (o botao "Entrar" do auth/login.html): POST /auth/login
// O que ENTRA: e-mail e senha
public record LoginDTO(@NotBlank String login, @NotBlank String senha) {
}
