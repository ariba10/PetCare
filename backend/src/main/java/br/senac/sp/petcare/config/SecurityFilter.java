package br.senac.sp.petcare.config;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.senac.sp.petcare.repository.UsuarioRepository;
import br.senac.sp.petcare.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// A CATRACA (tutorial 12, Passo 4): olha o cracha de TODO pedido, ANTES de ele
// chegar ao controller. Ela so IDENTIFICA quem e; quem DECIDE se pode entrar sao
// as regras do SecurityConfigurations (permitAll, hasRole...).
@Component
public class SecurityFilter extends OncePerRequestFilter { // roda UMA vez por pedido

  private final TokenService tokenService; // confere o cracha
  private final UsuarioRepository usuarioRepository; // busca o dono no banco

  public SecurityFilter(TokenService tokenService, UsuarioRepository usuarioRepository) {
    this.tokenService = tokenService;
    this.usuarioRepository = usuarioRepository;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {

    // 1. Pega o cracha no cabecalho Authorization (sem o "Bearer ")
    var token = this.recuperarToken(request);

    if (token != null) {
      // 2. Confere assinatura e validade; devolve o e-mail do dono (ou "")
      var login = tokenService.validarToken(token);

      if (!login.isBlank()) {
        // 3. Busca a pessoa no banco para saber os CRACHAS dela (perfis)
        UserDetails usuario = usuarioRepository.findByLogin(login).orElse(null);

        if (usuario != null) {
          // 4. Marca a pessoa como "identificada" SO NESTE pedido
          var authentication = new UsernamePasswordAuthenticationToken(
              usuario, null, usuario.getAuthorities());
          SecurityContextHolder.getContext().setAuthentication(authentication);
        }
      }
    }
    // 5. O pedido segue. Sem cracha valido ele segue SEM identificacao: se a rota
    // for privada, o Spring barra logo adiante com 403.
    filterChain.doFilter(request, response);
  }

  // Tira o cracha do cabecalho "Authorization: Bearer eyJhbGciOi..."
  // "Bearer " tem 7 caracteres: o substring(7) corta essa etiqueta
  private String recuperarToken(HttpServletRequest request) {
    var authHeader = request.getHeader("Authorization");
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      return null;
    }
    return authHeader.substring(7);
  }

}
