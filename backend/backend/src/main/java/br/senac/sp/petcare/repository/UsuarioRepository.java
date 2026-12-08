package br.senac.sp.petcare.repository;

// Optional = "caixa" que pode vir com a ficha ou vazia
import java.util.Optional;

// "Livro" do Spring Data com as buscas prontas (salvar, listar, achar, apagar)
import org.springframework.data.jpa.repository.JpaRepository;
// O "contrato" do Spring Security que o Usuario assina
import org.springframework.security.core.userdetails.UserDetails;

// A ficha com que este arquivista trabalha
import br.senac.sp.petcare.model.Usuario;

// JpaRepository<Usuario, Long>: guarda fichas de Usuario, numeradas por Long
// Ja vem pronto: findAll(), findById(id), save(usuario), deleteById(id), count()
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

  // "Ja existe alguem com este e-mail?" (o cadastro usa para barrar repetido)
  // O Spring monta a consulta SOZINHO pelo nome do metodo: exists + By + Login
  boolean existsByLogin(String login);

  // "Me de a ficha deste e-mail" (o login e a catraca usam)
  // Devolve a ficha como UserDetails, o tipo que o porteiro do Spring entende
  Optional<UserDetails> findByLogin(String login);

}
