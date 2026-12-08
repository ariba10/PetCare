package br.senac.sp.petcare.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.senac.sp.petcare.dto.LoginDTO;
import br.senac.sp.petcare.dto.RegisterDTO;
import br.senac.sp.petcare.dto.TokenDTO;
import br.senac.sp.petcare.model.Usuario;
import br.senac.sp.petcare.service.AutenticacaoService;
import br.senac.sp.petcare.service.TokenService;
import jakarta.validation.Valid;

// A RECEPCAO: cadastro e login (tutorial 12, Passo 3)
// As duas portas ficam LIVRES no SecurityConfigurations (senao ninguem
// conseguiria pegar o primeiro cracha)
@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

  private final AutenticacaoService service; // cadastra (senha com BCrypt)
  private final AuthenticationManager authenticationManager; // confere e-mail e senha
  private final TokenService tokenService; // fabrica o cracha

  // Injecao de dependencia: o Spring entrega os tres ajudantes prontos
  public AutenticacaoController(
      AutenticacaoService service,
      AuthenticationManager authenticationManager,
      TokenService tokenService) {
    this.service = service;
    this.authenticationManager = authenticationManager;
    this.tokenService = tokenService;
  }

  // POST /auth/register: "Criar conta" -> 201 (sem corpo)
  // @Valid confere o envelope (nome, e-mail, senha): campo errado -> 400
  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public void registrar(@RequestBody @Valid RegisterDTO dto) {
    service.registrar(dto);
  }

  // POST /auth/login: "Entrar" -> 200 com o cracha
  // E POST (e nao GET) porque a senha vai escondida no corpo, e nao na URL
  @PostMapping("/login")
  public TokenDTO login(@RequestBody @Valid LoginDTO dto) {
    // 1. Empacota o e-mail e a senha digitados
    var usernamePassword = new UsernamePasswordAuthenticationToken(dto.login(), dto.senha());

    // 2. O Spring chama o AutenticacaoService (acha a pessoa) e confere a senha
    // com o BCrypt. Senha errada -> para aqui, e o Spring responde 403.
    Authentication auth = this.authenticationManager.authenticate(usernamePassword);

    // 3. Senha certa: pega a ficha da pessoa (o "(Usuario)" e um cast:
    // "trate isto como um Usuario") e fabrica o cracha
    Usuario usuario = (Usuario) auth.getPrincipal();
    String token = tokenService.gerarToken(usuario);

    // 4. Devolve o cracha + nome + perfil em JSON
    return new TokenDTO(token, usuario.getNome(), usuario.getRole());
  }

}
