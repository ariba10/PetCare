package br.senac.sp.petcare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

// Cria o botao verde "Authorize" no Swagger, onde se cola o cracha (token).
// Depois, o Swagger manda sozinho o cabecalho "Authorization: Bearer <token>"
// (tutorial 12, Passo 5)
@SecurityScheme(name = "bearerToken", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@SpringBootApplication
public class PiPetcareApplication {

	public static void main(String[] args) {
		SpringApplication.run(PiPetcareApplication.class, args);
	}

}
