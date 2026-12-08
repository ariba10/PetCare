package br.senac.sp.petcare.model;

// enum = lista FECHADA de opcoes (ninguem inventa um perfil novo nem erra a grafia)
// Sao os 3 perfis ("crachas") que o professor do PI pediu:
//   ADMIN     = gerente geral da loja (pode tudo)
//   VENDEDOR  = cadastra e cuida dos proprios produtos
//   COMPRADOR = cliente que compra na loja
// (No material de DSW o nome e o mesmo: UserRole, com ADMIN e USER.)
public enum UserRole {
  ADMIN,
  VENDEDOR,
  COMPRADOR
}
