package br.senac.sp.petcare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// record = classe enxuta para os dados de ENTRADA (o envelope que o formulario "Fale conosco" manda)
// Sem id e sem dataHora: o id o banco cria, e a dataHora o servidor preenche
public record ContatoRequestDTO(

    // @NotBlank = recusa nulo, vazio ou so espacos
    @NotBlank String nome,

    // @Email = recusa texto sem formato de e-mail (ex.: "maria", sem @)
    @NotBlank @Email String email,

    // @Size(max = 1000) = no maximo 1000 letras (o mesmo tamanho da coluna no
    // banco)
    @NotBlank @Size(max = 1000) String mensagem) {
}