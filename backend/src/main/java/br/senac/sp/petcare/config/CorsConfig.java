package br.senac.sp.petcare.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// CORS = a lista de SITES autorizados a pedir dados a este back end pelo navegador.
// O site roda no Live Server (porta 5500) e o back end na 8080: sao enderecos diferentes,
// entao o navegador so entrega a resposta ao site se o back end disser que permite.
// (Sem isto, o Console mostrava: "blocked by CORS policy: No 'Access-Control-Allow-Origin'")
@Configuration
public class CorsConfig implements WebMvcConfigurer {

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**") // vale para todas as portas /api/...
        .allowedOrigins("http://127.0.0.1:5500", // o site no Live Server
            "http://localhost:5500") // (o mesmo site, pelo outro nome)
        .allowedMethods("GET", "POST", "PUT", "DELETE"); // os pedidos que o site vai fazer

    // A RECEPCAO (/auth/login e /auth/register): a tela de login do site
    // tambem precisa da permissao, senao o navegador barra o cracha na volta
    registry.addMapping("/auth/**")
        .allowedOrigins("http://127.0.0.1:5500",
            "http://localhost:5500")
        .allowedMethods("POST"); // entrar e criar conta sao POST
  }
}
