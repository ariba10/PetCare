package br.senac.sp.petcare.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// VERSAO FINAL (tutorial 12, Passo 5): a PORTARIA com as regras de cada perfil.
// A ORDEM importa: o Spring le de cima para baixo e usa a PRIMEIRA regra que servir.
@Configuration
@EnableWebSecurity
public class SecurityConfigurations {

  // A catraca que le o cracha (SecurityFilter)
  private final SecurityFilter securityFilter;

  public SecurityConfigurations(SecurityFilter securityFilter) {
    this.securityFilter = securityFilter;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        // CORS: deixa o site do Live Server (porta 5500) falar com a API.
        // Usa a lista do CorsConfig.java (sem isto, o navegador barra o site)
        .cors(Customizer.withDefaults())
        // Necessario para o console do H2 aparecer (ele usa "janelas" (frames))
        .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
        // STATELESS: o servidor nao guarda quem esta logado; cada pedido mostra o
        // cracha
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authorize -> authorize
            // 1. LIVRES: documentacao (Swagger), banco (H2), pagina de erro,
            // cadastro e login
            .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
                "/h2-console/**", "/error")
            .permitAll()
            .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()

            // 2. VITRINE ABERTA: o visitante VE produtos e categorias sem login
            // (resposta 2 do professor do PI)
            .requestMatchers(HttpMethod.GET, "/api/produtos/**", "/api/categorias/**").permitAll()

            // 3. FORMULARIO DE CONTATO da pagina inicial: o visitante pode enviar
            .requestMatchers(HttpMethod.POST, "/api/contatos").permitAll()

            // 4. PRODUTOS: cadastrar, alterar e apagar = VENDEDOR
            // (o ADMIN tambem passa: ele tem o cracha ROLE_VENDEDOR)
            .requestMatchers(HttpMethod.POST, "/api/produtos/**").hasRole("VENDEDOR")
            .requestMatchers(HttpMethod.PUT, "/api/produtos/**").hasRole("VENDEDOR")
            .requestMatchers(HttpMethod.DELETE, "/api/produtos/**").hasRole("VENDEDOR")

            // 5. CATEGORIAS: cadastrar, alterar e apagar = so o ADMIN
            .requestMatchers(HttpMethod.POST, "/api/categorias/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.PUT, "/api/categorias/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasRole("ADMIN")

            // 6. COMPRAR e AGENDAR = COMPRADOR (todo mundo logado tem este cracha)
            .requestMatchers(HttpMethod.POST, "/api/pedidos", "/api/agendamentos").hasRole("COMPRADOR")

            // 7. VER, ALTERAR e APAGAR pedidos, agendamentos e mensagens de contato
            // = so o ADMIN (o painel admin.html)
            .requestMatchers("/api/pedidos/**", "/api/agendamentos/**", "/api/contatos/**").hasRole("ADMIN")

            // 8. NEGAR POR PADRAO: o que nao foi liberado acima exige login
            .anyRequest().authenticated())
        // A nossa catraca roda ANTES do filtro de login padrao do Spring
        .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  // O gerente de login do Spring: junta o AutenticacaoService (acha a pessoa)
  // com o BCrypt (confere a senha). O AutenticacaoController usa no /auth/login.
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
  }

  // O "embaralhador" de senhas: BCrypt
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

}
