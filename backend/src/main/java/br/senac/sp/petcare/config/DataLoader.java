package br.senac.sp.petcare.config;

// BigDecimal = dinheiro exato
import java.math.BigDecimal;

// "Livros" do Spring: CommandLineRunner e a etiqueta @Component
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
// O "embaralhador" de senhas (BCrypt), criado no SecurityConfigurations
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// As fichas e os arquivistas que o DataLoader usa
import br.senac.sp.petcare.model.Categoria;
import br.senac.sp.petcare.model.Produto;
import br.senac.sp.petcare.model.UserRole;
import br.senac.sp.petcare.model.Usuario;
import br.senac.sp.petcare.repository.CategoriaRepository;
import br.senac.sp.petcare.repository.ProdutoRepository;
import br.senac.sp.petcare.repository.UsuarioRepository;

// @Component = o Spring cria este "funcionario" sozinho quando o app liga
// CommandLineRunner = "rode o metodo run() assim que o app terminar de ligar"
@Component
// @Profile("!test") = trabalha sempre, MENOS quando o robo de testes roda
// (perfil "test")
@Profile("!test")

public class DataLoader implements CommandLineRunner {

  // Os tres arquivistas (o DataLoader guarda fichas direto no banco)
  private final CategoriaRepository categoriaRepository;
  private final ProdutoRepository produtoRepository;
  private final UsuarioRepository usuarioRepository;
  // O embaralhador de senhas (BCrypt)
  private final PasswordEncoder passwordEncoder;

  // Injecao de dependencia: o Spring entrega os tres arquivistas e o embaralhador
  public DataLoader(CategoriaRepository categoriaRepository,
      ProdutoRepository produtoRepository,
      UsuarioRepository usuarioRepository,
      PasswordEncoder passwordEncoder) {
    this.categoriaRepository = categoriaRepository;
    this.produtoRepository = produtoRepository;
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
  }

  // A ROTINA: roda uma vez, logo depois que o app liga.
  // So arruma a loja se o banco estiver VAZIO (assim nao duplica a cada vez que
  // liga).
  @Override
  public void run(String... args) {
    if (categoriaRepository.count() == 0) {
      carregarCategoriasEProdutos();
    }
    if (usuarioRepository.count() == 0) {
      carregarUsuarios();
    }
    // Banco de ANTES da seguranca: as senhas estavam em texto puro -> embaralha
    embaralharSenhasAntigas();
  }

  // FERRAMENTA 1: cria uma categoria e devolve a ficha ja salva (com o id do
  // banco)
  private Categoria categoria(String nome) {
    Categoria c = new Categoria();
    c.setNome(nome);
    return categoriaRepository.save(c);
  }

  // FERRAMENTA 2: cria um produto na prateleira (categoria) indicada
  // O preco vem como TEXTO ("89.90") para o BigDecimal guardar exato, sem erro de
  // centavos
  private void produto(String nome, String descricao, String preco, int estoque,
      String imagem, Categoria categoria) {
    Produto p = new Produto();
    p.setNome(nome);
    p.setDescricao(descricao);
    p.setPreco(new BigDecimal(preco));
    p.setEstoque(estoque);
    p.setImagem(imagem);
    p.setCategoria(categoria);
    produtoRepository.save(p);
  }

  // LISTA 1: as 5 categorias do menu do site (admin.prod.html) e os 6 produtos
  // (storage.js)
  private void carregarCategoriasEProdutos() {
    Categoria alimentacao = categoria("Alimentação");
    Categoria brinquedos = categoria("Brinquedos");
    Categoria acessorios = categoria("Acessórios");
    Categoria higiene = categoria("Higiene");
    categoria("Saúde"); // ainda sem produto, mas ja aparece no menu

    produto("Ração Premium para Cães",
        "Alimentação completa e balanceada para cães de todas as idades.",
        "89.90", 20, "images/produto1.png", alimentacao);
    produto("Brinquedo Plastico Osso",
        "Brinquedo macio com apito interno para diversão.",
        "34.90", 15, "images/produto2.png", brinquedos);
    produto("Mordedor para Cães",
        "Brinquedo resistente para cães que gostam de morder.",
        "45.90", 12, "images/produto3.png", brinquedos);
    produto("Shampoo Curology",
        "Elimina pulgas e carrapatos, fórmula suave.",
        "29.90", 25, "images/produto4.png", higiene);
    produto("Oculus para Cães",
        "Para deixar seu cachorro estiloso e protegido do sol.",
        "19.90", 10, "images/produto5.png", acessorios);
    produto("Arranhados para gatos",
        "Para deixar seu gato feliz e protegido.",
        "39.90", 8, "images/produto6.png", brinquedos);
  }

  // LISTA 2: um usuario de teste para cada perfil.
  // passwordEncoder.encode("admin123") = a senha vai para o banco EMBARALHADA
  // (BCrypt)
  private void carregarUsuarios() {
    usuarioRepository.save(new Usuario("Admin", "admin@petcare.com.br",
        passwordEncoder.encode("admin123"), UserRole.ADMIN));
    usuarioRepository.save(new Usuario("Vendedor Teste", "vendedor@petcare.com.br",
        passwordEncoder.encode("vendedor123"), UserRole.VENDEDOR));
    usuarioRepository.save(new Usuario("Comprador Teste", "comprador@petcare.com.br",
        passwordEncoder.encode("comprador123"), UserRole.COMPRADOR));
  }

  // CONSERTO DO BANCO ANTIGO: quem foi gravado antes da seguranca tem a senha em
  // texto puro ("admin123"). Toda senha do BCrypt comeca com "$2a$"; a que nao
  // comeca e embaralhada agora. Roda a cada vez que o app liga, mas so mexe
  // em quem ainda nao foi embaralhado.
  private void embaralharSenhasAntigas() {
    for (Usuario u : usuarioRepository.findAll()) {
      if (!u.getSenha().startsWith("$2a$")) {
        u.setSenha(passwordEncoder.encode(u.getSenha()));
        usuarioRepository.save(u);
      }
    }
  }

}
