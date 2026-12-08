package br.senac.sp.petcare.service;

// Instant = um momento no relogio universal (UTC); ChronoUnit = unidade de tempo (horas)
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// A biblioteca da Auth0 (java-jwt), que entrou no pom.xml
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;

import br.senac.sp.petcare.model.Usuario;

// O "RH" que FABRICA e CONFERE crachas (tokens JWT) (tutorial 12, Passo 2)
//   gerarToken   -> no login certo, fabrica o cracha
//   validarToken -> em cada pedido, confere o cracha e diz de quem ele e
@Service
public class TokenService {

  // A chave secreta que ASSINA os crachas.
  // @Value le a linha api.security.token.secret do application.properties
  @Value("${api.security.token.secret}")
  private String secret;

  // FABRICAR o cracha. Entra: o usuario que acertou a senha | Sai: o token (texto
  // comprido)
  public String gerarToken(Usuario usuario) {
    try {
      Algorithm algorithm = Algorithm.HMAC256(secret); // o "carimbo" com a chave secreta
      return JWT.create()
          .withIssuer("API PetCare") // quem emitiu o cracha
          .withSubject(usuario.getUsername()) // o login (e-mail) do dono, guardado dentro
          .withExpiresAt(gerarDataExpiracao()) // a validade
          .sign(algorithm); // assina com o carimbo
    } catch (JWTCreationException exception) {
      throw new RuntimeException("Erro ao gerar token JWT", exception);
    }
  }

  // CONFERIR o cracha. Entra: o token | Sai: o login do dono, ou "" (vazio) se
  // nao vale
  public String validarToken(String token) {
    try {
      Algorithm algorithm = Algorithm.HMAC256(secret); // o MESMO carimbo
      return JWT.require(algorithm)
          .withIssuer("API PetCare") // exige o MESMO emissor
          .build()
          .verify(token) // assinatura certa e dentro da validade?
          .getSubject(); // devolve o login guardado no cracha
    } catch (JWTVerificationException exception) {
      return ""; // cracha falso, alterado ou vencido
    }
  }

  // A VALIDADE do cracha: 2 horas a partir de agora (relogio universal, UTC)
  private Instant gerarDataExpiracao() {
    return Instant.now().plus(2, ChronoUnit.HOURS);
  }

}
