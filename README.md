# PetCare

Projeto Integrador 3° Semestre ADS

PetCare é um projeto web voltado a serviços e cuidados para animais de estimação. O site apresenta serviços como banho, hospedagem e atendimento veterinário, além de recursos de agendamento e produtos.

## Estrutura

- `backend/` — API REST desenvolvida com Spring Boot.
- `frontend/` — site do PetCare, com páginas e arquivos de HTML, CSS e JavaScript.

## Como iniciar o backend

Requisito: JDK 21 ou superior.

No PowerShell, a partir da raiz deste repositório:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

O backend está pronto quando o log indicar `Started PiPetcareApplication`. Para encerrar, pressione `Ctrl+C` no terminal e confirme com `S` se solicitado.

Na primeira vez, o backend cria sozinho as categorias, os produtos e as contas de teste (abaixo).

## Como iniciar o frontend

O frontend é composto por arquivos estáticos. No VS Code, instale a extensão **Live Server**, abra `frontend/index.html` e selecione **Open with Live Server**. O site ficará disponível em `http://127.0.0.1:5500`; mantenha o backend iniciado em outro terminal para usar as funções conectadas à API.

## Contas de teste

| Perfil    | Login (e-mail)             | Senha          |
| --------- | -------------------------- | -------------- |
| ADMIN     | `admin@petcare.com.br`     | `admin123`     |
| VENDEDOR  | `vendedor@petcare.com.br`  | `vendedor123`  |
| COMPRADOR | `comprador@petcare.com.br` | `comprador123` |

Toda conta criada pela tela **Criar conta** do site entra como **COMPRADOR**. As senhas ficam guardadas no banco embaralhadas (BCrypt).

## Login e permissões

O login (`POST /auth/login`) devolve um **token JWT** que vale **2 horas**. O site guarda o token e o envia no cabeçalho `Authorization: Bearer <token>` em tudo o que é protegido. Sem permissão, a API responde **403**.

| Quem                  | O que pode fazer                                                                                         |
| --------------------- | -------------------------------------------------------------------------------------------------------- |
| Visitante (sem login) | ver produtos e categorias; enviar mensagem pelo formulário de contato; criar conta                       |
| COMPRADOR             | tudo do visitante + comprar (`POST /api/pedidos`) e agendar (`POST /api/agendamentos`)                   |
| VENDEDOR              | tudo do comprador + cadastrar, alterar e apagar produtos                                                 |
| ADMIN                 | tudo + categorias e o painel do administrador: ver e apagar pedidos, agendamentos e mensagens de contato |

**No Swagger:** abra `POST /auth/login` → *Try it out* → envie `{ "login": "admin@petcare.com.br", "senha": "admin123" }` → copie o `token` da resposta → botão **Authorize** → cole → **Authorize**.

## Testes do backend

Na raiz do repositório, execute a suíte completa (33 testes):

```powershell
.\backend\mvnw.cmd -f backend\pom.xml test
```

| Classe de teste             | O que confere                                                                                            |
| --------------------------- | -------------------------------------------------------------------------------------------------------- |
| `ProdutoControllerTest`     | cadastro, validações (400), categoria inexistente, 404 e permissões                                      |
| `PedidoControllerTest`      | compra pelo token do comprador, frete, baixa de estoque, 409 de estoque, 404, carrinho vazio (400) e 403 |
| `AgendamentoControllerTest` | fluxo completo, validações, horário ocupado (409) e 404                                                  |
| `AgendamentoRepositoryTest` | gravação e a busca de horário ocupado no banco                                                           |
| `ContatoControllerTest`     | envio livre (201), e-mail e tamanho (400), leitura só do ADMIN (403)                                     |
| `PiPetcareApplicationTests` | o projeto sobe sem erro                                                                                  |

Para executar somente uma classe, por exemplo os testes de integração dos endpoints de agendamento:

```powershell
.\backend\mvnw.cmd -f backend\pom.xml -Dtest=AgendamentoControllerTest test
```

Os testes manuais (pelo Swagger e pelo site) estão em `docs/testes-manuais.md`.

## Ferramentas locais

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- Console H2: <http://localhost:8080/h2-console>
  - JDBC URL: `jdbc:h2:file:./data/petcare`
  - Usuário: `sa`
  - Senha: em branco

## Integrantes

- Ariel Santana Matos
- Oswaldo Rocha
- Julio Cesar
  