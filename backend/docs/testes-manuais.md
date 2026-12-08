# Testes manuais da Categoria

**Data da execução:** 06/11/2026

**API testada:** <http://localhost:8080/api/categorias><br>
**Swagger UI:** <http://localhost:8080/swagger-ui/index.html>

As requisições foram executadas contra o backend local, com o Swagger UI aberto. O caso 1 criou a categoria de teste com ID `3`; esse mesmo ID foi usado nos casos seguintes e removido no caso 8.

| Caso | Pedido                                               | Esperado                          | Obtido                                     | Passou? |
| ---: | ---------------------------------------------------- | --------------------------------- | ------------------------------------------ | ------- |
|    1 | `POST /api/categorias` — `{ "nome": "Alimentação" }` | `201 Created` e resposta com `id` | `201`; `{"id":3,"nome":"Alimentação"}`     | Sim     |
|    2 | `GET /api/categorias`                                | `200 OK` e lista                  | `200`; lista incluiu a categoria de ID `3` | Sim     |
|    3 | `GET /api/categorias/3`                              | `200 OK`                          | `200`; `{"id":3,"nome":"Alimentação"}`     | Sim     |
|    4 | `GET /api/categorias/999`                            | `404 Not Found`                   | `404`                                      | Sim     |
|    5 | `POST /api/categorias` — `{ "nome": "" }`            | `400 Bad Request`                 | `400`                                      | Sim     |
|    6 | `POST /api/categorias` — `{ "nome": " " }`           | `400 Bad Request`                 | `400`                                      | Sim     |
|    7 | `PUT /api/categorias/3` — `{ "nome": "Ração" }`      | `200 OK`                          | `200`; `{"id":3,"nome":"Ração"}`           | Sim     |
|    8 | `DELETE /api/categorias/3`                           | `204 No Content`                  | `204`; sem corpo de resposta               | Sim     |
|    9 | `GET /api/categorias/3`                              | `404 Not Found`                   | `404`                                      | Sim     |

## Produto

**Data da execução:** 08/11/2026

**API testada:** <http://localhost:8080/api/produtos><br>
**Swagger UI:** <http://localhost:8080/swagger-ui/index.html>

Foi criada a categoria de teste `C = 9` (`Alimentação`). O produto principal foi criado com `P = 7`; o teste de estoque zero criou o produto `8`. Os casos 1–17 corresponderam ao esperado. No caso exploratório 18, a exclusão da categoria foi impedida pela chave estrangeira, pois ainda havia um produto ligado a ela. Após registrar o resultado, os dados de teste restantes (produto 8 e categoria 9) foram removidos.

| Caso | Pedido                                                                | Esperado                                            | Obtido                                                                                    | Passou?            |
| ---: | --------------------------------------------------------------------- | --------------------------------------------------- | ----------------------------------------------------------------------------------------- | ------------------ |
|    1 | `POST /api/produtos` — JSON-base com `categoriaId: 9`                 | `201 Created` e resposta com `nomeCategoria`        | `201`; produto `id: 7`, `nomeCategoria: "Alimentação"`                                    | Sim                |
|    2 | `GET /api/produtos`                                                   | `200 OK`, lista com o produto                       | `200`; lista incluiu o produto de ID `7`                                                  | Sim                |
|    3 | `GET /api/produtos/7`                                                 | `200 OK`                                            | `200`; produto de ID `7` retornado                                                        | Sim                |
|    4 | `GET /api/produtos/999`                                               | `404 Not Found`                                     | `404`                                                                                     | Sim                |
|    5 | `POST /api/produtos` — JSON-base com `categoriaId: 99`                | `400 Bad Request`, mensagem `Categoria inexistente` | `400`; mensagem `Categoria inexistente`                                                   | Sim                |
|    6 | `POST /api/produtos` — JSON-base com `nome: ""`                       | `400 Bad Request`                                   | `400`                                                                                     | Sim                |
|    7 | `POST /api/produtos` — JSON-base com `preco: 0`                       | `400 Bad Request`                                   | `400`                                                                                     | Sim                |
|    8 | `POST /api/produtos` — JSON-base com `preco: -5`                      | `400 Bad Request`                                   | `400`                                                                                     | Sim                |
|    9 | `POST /api/produtos` — JSON-base com `estoque: -1`                    | `400 Bad Request`                                   | `400`                                                                                     | Sim                |
|   10 | `POST /api/produtos` — JSON-base com `estoque: 0`                     | `201 Created`                                       | `201`; produto de ID `8` criado com estoque `0`                                           | Sim                |
|   11 | `POST /api/produtos` — JSON-base sem `categoriaId`                    | `400 Bad Request`                                   | `400`                                                                                     | Sim                |
|   12 | `PUT /api/produtos/7` — JSON-base com `preco: 79.90`                  | `200 OK` e preço atualizado                         | `200`; resposta com preço `79.90`                                                         | Sim                |
|   13 | `PUT /api/produtos/999` — JSON-base                                   | `404 Not Found`                                     | `404`                                                                                     | Sim                |
|   14 | `PUT /api/produtos/7` — JSON-base com `categoriaId: 99`               | `400 Bad Request`                                   | `400`; mensagem `Categoria inexistente`                                                   | Sim                |
|   15 | `DELETE /api/produtos/7`                                              | `204 No Content`                                    | `204`; sem corpo de resposta                                                              | Sim                |
|   16 | `GET /api/produtos/7`                                                 | `404 Not Found`                                     | `404`                                                                                     | Sim                |
|   17 | `DELETE /api/produtos/999`                                            | `404 Not Found`                                     | `404`                                                                                     | Sim                |
|   18 | `DELETE /api/categorias/9` com o produto de estoque zero ainda ligado | Exploratório; regra não definida                    | `500 Internal Server Error`; violação de chave estrangeira ao excluir categoria vinculada | N/A — exploratório |

## Pedido

**Data da execução:** 09/11/2026

**API testada:** <http://localhost:8080/api/pedidos><br>
**Swagger UI:** <http://localhost:8080/swagger-ui/index.html>

Os testes usaram o comprador de ID `3` e o produto de ID `1` (R$ 89,90; estoque inicial `20`). O pedido do caso 1 foi criado como `PET-000001` e mantido no banco. O pedido do caso 2 foi criado como `PET-000002` e excluído no caso 13. Ao final, o estoque ficou em `16`.

| Caso | Pedido                                                                               | Esperado                                                              | Obtido                                                                                       | Passou?            |
| ---: | ------------------------------------------------------------------------------------ | --------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- | ------------------ |
|    1 | `POST /api/pedidos` — JSON-base com `compradorId: 3`, `produtoId: 1`, quantidade `1` | `201 Created`, número `PET-...`, frete `15.90`, total preço + frete   | `201`; `PET-000001`, subtotal `89.90`, frete `15.90`, total `105.80`                         | Sim                |
|    2 | `POST /api/pedidos` — mesmo JSON com quantidade `3`                                  | `201 Created`, frete grátis para subtotal acima de `200`              | `201`; `PET-000002`, subtotal `269.70`, frete `0`, total `269.70`                            | Sim                |
|    3 | `GET /api/produtos/1`                                                                | Estoque reduzido em `1 + 3` unidades                                  | `200`; estoque passou de `20` para `16`                                                      | Sim                |
|    4 | `POST /api/pedidos` — quantidade `9999`                                              | `409 Conflict`; mensagem de estoque insuficiente e estoque inalterado | `409`; mensagem `Estoque insuficiente para Ração Premium para Cães`; estoque permaneceu `16` | Sim                |
|    5 | `POST /api/pedidos` — `produtoId: 999`                                               | `404 Not Found`; produto não encontrado                               | `404`; mensagem `Produto nao encontrado: 999`                                                | Sim                |
|    6 | `POST /api/pedidos` — `compradorId: 999`                                             | `400 Bad Request`; comprador inexistente                              | `400`; mensagem `Comprador inexistente`                                                      | Sim                |
|    7 | `POST /api/pedidos` — `itens: []`                                                    | `400 Bad Request`                                                     | `400`; falha de validação                                                                    | Sim                |
|    8 | `POST /api/pedidos` — quantidade `0`                                                 | `400 Bad Request`                                                     | `400`; falha de validação                                                                    | Sim                |
|    9 | `POST /api/pedidos` — `endereco: ""`                                                 | `400 Bad Request`                                                     | `400`; falha de validação                                                                    | Sim                |
|   10 | `GET /api/pedidos`                                                                   | `200 OK`, lista com os pedidos                                        | `200`; lista retornou os 2 pedidos antes da exclusão                                         | Sim                |
|   11 | `GET /api/pedidos/1` (caso 1)                                                        | `200 OK`                                                              | `200`; pedido `PET-000001` retornado                                                         | Sim                |
|   12 | `GET /api/pedidos/999`                                                               | `404 Not Found`                                                       | `404`                                                                                        | Sim                |
|   13 | `DELETE /api/pedidos/2` (caso 2); depois `GET /api/pedidos/2`                        | `204 No Content`; depois `404 Not Found`                              | `204`; consulta posterior retornou `404`                                                     | Sim                |
|   14 | `DELETE /api/pedidos/999`                                                            | `404 Not Found`                                                       | `404`                                                                                        | Sim                |
|   15 | Exploratório: consultar o estoque após excluir o pedido do caso 2                    | Anotar se o estoque voltou                                            | O estoque permaneceu em `16`; excluir o pedido não repôs as 3 unidades                       | N/A — exploratório |

## Agendamento

**Data dos testes manuais de repositório:** 13/11/2026

**Teste automatizado:** `backend/src/test/java/br/senac/sp/petcare/repository/AgendamentoRepositoryTest.java`<br>
**Comando específico:** `.\backend\mvnw.cmd -f backend\pom.xml -Dtest=AgendamentoRepositoryTest test`

Os testes usam o banco H2 de teste (`@DataJpaTest`). O agendamento de exemplo tem tutor `Ana Souza`, pet `Rex`, serviço `Banho e Tosa`, data `10/12/2026` e horário `14:30`.

| Caso | Operação                                                                                                                    | Esperado                                                                                         | Obtido                                                                                                            | Passou? |
| ---: | --------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------- | ------- |
|    1 | Salvar o agendamento e buscá-lo pelo ID                                                                                     | ID gerado e todos os campos persistidos iguais aos enviados                                      | ID gerado; tutor, pet, serviço, data e horário recuperados corretamente                                           | Sim     |
|    2 | Consultar `existsByServicoAndDataAndHora` para o horário cadastrado e para combinações com serviço, data ou hora diferentes | `true` para a combinação cadastrada; `false` quando qualquer um dos três campos não corresponder | Retornou `true` para `Banho e Tosa`, `10/12/2026`, `14:30`; retornou `false` para as três combinações divergentes | Sim     |

## Testes de integração dos endpoints

O backend também possui testes automatizados HTTP com `MockMvc` em `backend/src/test/java/br/senac/sp/petcare/controller/AgendamentoControllerTest.java`. Eles exercitam o fluxo de criação, consulta, atualização e exclusão, validação de dados, horários duplicados, conflito ao atualizar e respostas 404.

Execute com `.\backend\mvnw.cmd -f backend\pom.xml -Dtest=AgendamentoControllerTest test`. Para rodar todos os testes, use `.\backend\mvnw.cmd -f backend\pom.xml test`.

Os testes do repositório acima verificam persistência e consulta diretamente; os testes de integração verificam as requisições HTTP da API. A execução manual pelo Swagger ainda pode ser feita em <http://localhost:8080/swagger-ui/index.html>.
## Segurança (login, token e perfis)

**Datas da execução:** 13/11/2026 a 15/11/2026 (Swagger e site)

**Swagger UI:** <http://localhost:8080/swagger-ui/index.html> (login em `POST /auth/login` e o token colado no botão **Authorize**)<br>
**Site:** <http://127.0.0.1:5500/frontend/index.html> (Live Server)

Contas usadas: `admin@petcare.com.br` / `admin123` (ADMIN), `vendedor@petcare.com.br` / `vendedor123` (VENDEDOR), `comprador@petcare.com.br` / `comprador123` (COMPRADOR) e `teste1@petcare.com.br` (COMPRADOR criado pela tela Criar conta).

| Caso | Pedido                                                               | Esperado                                       | Obtido                                                                 | Passou? |
| ---: | -------------------------------------------------------------------- | ---------------------------------------------- | ---------------------------------------------------------------------- | ------- |
|    1 | Console H2: `SELECT * FROM USUARIO`                                  | Senhas embaralhadas (BCrypt)                   | As 3 senhas começam com `$2a$10$`                                      | Sim     |
|    2 | `GET /api/produtos` sem login                                        | `200 OK` (vitrine aberta)                      | `200`                                                                  | Sim     |
|    3 | `GET /api/pedidos` sem login                                         | `403 Forbidden`                                | `403`                                                                  | Sim     |
|    4 | `GET /api/produtos/999`                                              | `404 Not Found`                                | `404`                                                                  | Sim     |
|    5 | `POST /auth/login` com o ADMIN                                       | `200 OK` com `token`, `nome` e `role`          | `200`; `"nome": "Admin"`, `"role": "ADMIN"` e o token                  | Sim     |
|    6 | `POST /auth/register` sem o campo `nome`                             | `400 Bad Request`                              | `400`; nada gravado                                                    | Sim     |
|    7 | `GET /api/pedidos` com o token do COMPRADOR                          | `403 Forbidden` (lista de pedidos só do ADMIN) | `403` (o `Curl` mostrava `Authorization: Bearer ...`)                  | Sim     |
|    8 | Site: Entrar com o ADMIN → painel do administrador                   | Pedidos lidos do banco com o token             | Painel com os pedidos do banco                                         | Sim     |
|    9 | Site: visitante clica em Confirmar pedido                            | Pedir login e ir para Entrar                   | "Para finalizar a compra, entre na sua conta." e tela Entrar           | Sim     |
|   10 | Site: compra logado como `teste1@petcare.com.br`                     | `201`; comprador vem do token                  | Pedido `PET-000067`, cliente "Teste Um"                                | Sim     |
|   11 | Site: COMPRADOR abre a tela de produtos (`produtos/admin.prod.html`) | Barrado (só VENDEDOR ou ADMIN)                 | "Acesso restrito: entre como vendedor ou administrador." e tela Entrar | Sim     |
|   12 | Site: VENDEDOR altera um produto                                     | `200`; alteração gravada                       | Alteração gravada                                                      | Sim     |
|   13 | Site: token vencido ou login antigo, sem token                       | Sair sozinho ao abrir a loja                   | Aviso "Seu login expirou" e topo volta a mostrar Entrar                | Sim     |

## Contato

**Data da execução:** 24/11/2026

**API testada:** <http://localhost:8080/api/contatos><br>
**Site:** formulário "Fale conosco" no fim de `frontend/index.html`

| Caso | Pedido                                                                                                     | Esperado                                         | Obtido                                                             | Passou? |
| ---: | ---------------------------------------------------------------------------------------------------------- | ------------------------------------------------ | ------------------------------------------------------------------ | ------- |
|    1 | Swagger: lista de portas do `contato-controller`                                                           | `GET`, `POST`, `GET /{id}` e `DELETE`; sem `PUT` | As 4 portas, sem `PUT`                                             | Sim     |
|    2 | Site, sem login: Nome `Maria Silva`, E-mail `maria@email.com`, Mensagem `Voces abrem no domingo?` → Enviar | `201`; "Mensagem enviada com sucesso!"           | Aviso de sucesso e formulário limpo                                | Sim     |
|    3 | Console H2: `SELECT * FROM CONTATO`                                                                        | 1 linha, com a data e hora do servidor           | ID `1`, `DATA_HORA` `2026-11-24 14:30:11`, e-mail, mensagem e nome | Sim     |
|    4 | `GET /api/contatos` sem token                                                                              | `403 Forbidden`                                  | `403`                                                              | Sim     |
|    5 | Página inicial depois do formulário de contato ligado à API                                                | Produtos em destaque aparecem; Console sem erro  | 4 cartões de destaque; sem erro no Console                         | Sim     |

**Teste automatizado:** `backend/src/test/java/br/senac/sp/petcare/controller/ContatoControllerTest.java` (6 casos: envio sem login `201`, e-mail inválido `400`, mensagem com mais de 1000 caracteres `400`, visitante e COMPRADOR lendo `403`, ADMIN lista/busca/apaga e depois `404`). Suíte completa: **31 testes, 0 falhas** (24/11/2026).

## Agendamento pelo site

**Data da execução:** 24/11/2026

**Tela:** `frontend/agendamento.html` (botão **📅 Agendar** do topo) e o painel `frontend/admin/admin.html`

| Caso | Pedido                                                                                           | Esperado                                                              | Obtido                                                                  | Passou? |
| ---: | ------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------- | ----------------------------------------------------------------------- | ------- |
|    1 | Sem login: abrir a tela e Confirmar                                                              | Lista escondida; "Para agendar, entre na sua conta." e ir para Entrar | Frase no lugar da lista, aviso e tela Entrar                            | Sim     |
|    2 | Logado como COMPRADOR (`teste1@petcare.com.br`): Ana Souza, Rex, Banho e Tosa, 10/12/2026, 14:30 | `201`; "Agendamento salvo com sucesso!"; lista continua escondida     | Aviso de sucesso; frase no lugar da lista                               | Sim     |
|    3 | Repetir exatamente o caso 2                                                                      | `409 Conflict` "Horario ja ocupado para este servico"                 | "Erro 409: Horario ja ocupado para este servico"; formulário preenchido | Sim     |
|    4 | Logado como ADMIN: abrir a tela de agendamento                                                   | Lista com o agendamento e o botão Excluir                             | "Rex — Banho e Tosa · Ana Souza · 10/12/2026 às 14:30" e Excluir        | Sim     |
|    5 | Painel do administrador → Agendamentos                                                           | Data `dd/mm/aaaa` e hora `hh:mm`                                      | `10/12/2026` e `14:30`                                                  | Sim     |
|    6 | Painel → Excluir → OK                                                                            | `204`; a linha some                                                   | Agendamentos `0`; "Nenhum agendamento realizado ainda."                 | Sim     |
