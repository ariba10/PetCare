package br.senac.sp.petcare.dto;

import br.senac.sp.petcare.model.UserRole;

// Envelope da RESPOSTA do login: o que SAI
//   token = o CRACHA (JWT), que o site manda em cada pedido: "Authorization: Bearer <token>"
//   nome  = para o cabecalho do site mostrar "Ola, Fulano" (main.js)
//   role  = o perfil, para o site saber se mostra o link do painel do admin
// (No exemplo do professor so vem o token; o nome e o perfil sao o que o site do PI precisa.)
public record TokenDTO(String token, String nome, UserRole role) {
}
