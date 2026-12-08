package br.senac.sp.petcare.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.senac.sp.petcare.dto.RegisterDTO;
import br.senac.sp.petcare.model.UserRole;
import br.senac.sp.petcare.model.Usuario;
import br.senac.sp.petcare.repository.UsuarioRepository;

// O gerente do CADASTRO e do LOGIN (tutoriais 11 e 12)
// implements UserDetailsService = "contrato" com o Spring Security: no login, o
// porteiro do Spring chama o loadUserByUsername para achar a pessoa no banco
@Service
public class AutenticacaoService implements UserDetailsService {

  private final UsuarioRepository repository;
  private final PasswordEncoder passwordEncoder; // o embaralhador BCrypt

  // Injecao de dependencia: o Spring entrega o arquivista e o embaralhador
  public AutenticacaoService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
  }

  // LOGIN: o porteiro do Spring pergunta "quem e este e-mail?"
  // Se nao achar -> UsernameNotFoundException (o login falha)
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return repository.findByLogin(username)
        .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
  }

  // CADASTRO: a tela "Criar conta" do site
  public void registrar(RegisterDTO dto) {
    // E-mail repetido -> 400 (a mesma regra do professor)
    if (repository.existsByLogin(dto.login())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este login já está em uso!");
    }
    // Embaralha a senha com BCrypt ANTES de gravar
    String senhaCriptografada = passwordEncoder.encode(dto.senha());
    // Todo cadastro publico nasce COMPRADOR (o perfil nao vem do JSON)
    Usuario novoUsuario = new Usuario(dto.nome(), dto.login(), senhaCriptografada,
        UserRole.COMPRADOR);
    repository.save(novoUsuario);
  }

}
