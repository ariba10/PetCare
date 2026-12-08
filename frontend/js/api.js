/* ============================================================
   PetCare — api.js
   UM LUGAR SO para conversar com o back end (Spring Boot, porta 8080).
   Busca os produtos no BANCO e guarda no formato que o site ja usa
   (petcare_produtos), para as paginas continuarem funcionando igual.
   ============================================================ */

// Endereco do back end (o site roda no Live Server, porta 5500; o back end na 8080)
const API_URL = 'http://localhost:8080/api';

const Api = (() => {

  /* "Alimentação" -> "alimentacao": e o texto que o site usa no p.cat,
     no CAT_LABEL e nos botoes de filtro (data-cat) */
  function paraSlug(nome) {
    return (nome || '')
      .normalize('NFD').replace(/[\u0300-\u036f]/g, '') // tira os acentos
      .toLowerCase();
  }

  /* O CRACHA: pega o token guardado no login (auth/script.js, chave
     usuarioLogado) e monta os cabecalhos do pedido.
     Logado     -> vai a linha "Authorization: Bearer eyJ..." (o cracha)
     Sem login  -> vai sem a linha (nas portas protegidas, a portaria responde 403) */
  function cabecalhos() {
    const usuario = JSON.parse(localStorage.getItem('usuarioLogado') || 'null');
    const h = { 'Content-Type': 'application/json' }; // "vai JSON no corpo"
    if (usuario && usuario.token) {
      h['Authorization'] = 'Bearer ' + usuario.token;  // "este e o meu cracha"
    }
    return h;
  }

  /* Busca GET /api/produtos e converte cada produto para o formato do site
     (a vitrine e LIVRE: nao precisa de cracha) */
  async function carregarProdutos() {
    const resposta = await fetch(`${API_URL}/produtos`);
    if (!resposta.ok) {
      throw new Error('Erro ' + resposta.status + ' ao buscar os produtos');
    }
    const produtos = await resposta.json();

    const convertidos = produtos.map(p => ({
      id: p.id,
      nome: p.nome,
      descricao: p.descricao,
      preco: p.preco,
      estoque: p.estoque,
      img: p.imagem,                   // back end: imagem -> site: img
      cat: paraSlug(p.nomeCategoria),  // "Alimentação" -> "alimentacao"
      categoriaId: p.categoriaId,
    }));

    // Guarda onde a vitrine ja le (Storage.getList('petcare_produtos'))
    Storage.set('petcare_produtos', convertidos);
    return convertidos;
  }

  /* ===== GRAVAR NO BANCO (tela do admin) ===== */

  /* O site guarda a categoria como texto ("alimentacao");
     o back end quer o NUMERO dela (categoriaId).
     Pergunta ao back end a lista de categorias e acha o numero. */
  async function buscarCategoriaId(slug) {
    const resposta = await fetch(`${API_URL}/categorias`);
    const categorias = await resposta.json();
    const achada = categorias.find(c => paraSlug(c.nome) === slug);
    if (!achada) {
      throw new Error('Categoria nao encontrada no banco: ' + slug);
    }
    return achada.id;
  }

  /* Converte o formulario do site para o envelope que o back end espera
     (ProdutoRequestDTO): img -> imagem; cat -> categoriaId */
  async function paraBackEnd(dados) {
    return {
      nome: dados.nome,
      descricao: dados.descricao,
      preco: dados.preco,
      estoque: dados.estoque,
      imagem: dados.img,
      categoriaId: await buscarCategoriaId(dados.cat),
    };
  }

  /* Se o back end recusar (400, 403, 404...), le a mensagem dele
     (ex.: "Categoria inexistente") e vira um erro para a tela mostrar */
  async function conferirResposta(resposta) {
    if (resposta.ok) return;
    // 403 = a portaria barrou: sem login, perfil sem permissao ou cracha vencido (2 horas)
    if (resposta.status === 403) {
      throw new Error('Erro 403: acesso negado. Entre com um perfil que tenha permissao (o login vale 2 horas).');
    }
    let mensagem = 'Erro ' + resposta.status;
    try {
      const corpo = await resposta.json();
      if (corpo.message) mensagem += ': ' + corpo.message;
      // @Valid recusou o envelope: troca a frase tecnica do Spring por uma frase simples
      if (resposta.status === 400 && String(corpo.message).startsWith('Validation failed')) {
        mensagem = 'Erro 400: confira os dados. Algum campo esta vazio ou invalido (ex.: data no passado, preco zero ou negativo, e-mail errado).';
      }
    } catch (e) { /* resposta sem corpo */ }
    throw new Error(mensagem);
  }

  /* POST /api/produtos = CRIAR (o back end responde 201) — cracha de VENDEDOR */
  async function criarProduto(dados) {
    const resposta = await fetch(`${API_URL}/produtos`, {
      method: 'POST',
      headers: cabecalhos(), // JSON + o cracha
      body: JSON.stringify(await paraBackEnd(dados)),
    });
    await conferirResposta(resposta);
  }

  /* PUT /api/produtos/{id} = ATUALIZAR (o back end responde 200) — cracha de VENDEDOR */
  async function atualizarProduto(id, dados) {
    const resposta = await fetch(`${API_URL}/produtos/${id}`, {
      method: 'PUT',
      headers: cabecalhos(),
      body: JSON.stringify(await paraBackEnd(dados)),
    });
    await conferirResposta(resposta);
  }

  /* DELETE /api/produtos/{id} = APAGAR (o back end responde 204, sem corpo) — cracha de VENDEDOR */
  async function apagarProduto(id) {
    const resposta = await fetch(`${API_URL}/produtos/${id}`, {
      method: 'DELETE',
      headers: cabecalhos(),
    });
    await conferirResposta(resposta);
  }

  /* ===== A COMPRA (tela de revisao do checkout) ===== */

  /* POST /api/pedidos = CRIAR O PEDIDO (o back end responde 201) — cracha de COMPRADOR
     O site manda SO o id e a quantidade de cada item: o PRECO, o frete
     e o total quem calcula e o back end (PedidoService), com os dados do banco.
     O COMPRADOR vem do cracha (o back end le quem esta logado).
     Volta o pedido gravado (com o numero PET-000001, subtotal, frete e total). */
  async function criarPedido(pedido) {
    const resposta = await fetch(`${API_URL}/pedidos`, {
      method: 'POST',
      headers: cabecalhos(), // JSON + o cracha
      body: JSON.stringify(pedido),
    });
    await conferirResposta(resposta); // 400, 403, 404 ou 409 "Estoque insuficiente" viram erro
    return resposta.json();           // o pedido que o banco gravou
  }

  /* ===== OS PEDIDOS (tela do admin) ===== */

  /* GET /api/pedidos = LISTAR todos os pedidos gravados no banco (200) — cracha de ADMIN
     Cada pedido vem no formato do PedidoResponseDTO:
     id, numero, dataHora, nomeComprador, formaPagamento, total... */
  async function listarPedidos() {
    const resposta = await fetch(`${API_URL}/pedidos`, { headers: cabecalhos() });
    await conferirResposta(resposta);
    return resposta.json();
  }

  /* DELETE /api/pedidos/{id} = APAGAR um pedido (o back end responde 204, sem corpo) — cracha de ADMIN */
  async function apagarPedido(id) {
    const resposta = await fetch(`${API_URL}/pedidos/${id}`, {
      method: 'DELETE',
      headers: cabecalhos(),
    });
    await conferirResposta(resposta);
  }

  async function criarAgendamento(dados) {
    const resposta = await fetch(`${API_URL}/agendamentos`, {
      method: 'POST',
      headers: cabecalhos(),
      body: JSON.stringify(dados),
    });
    await conferirResposta(resposta);
    return resposta.json();
  }

  async function listarAgendamentos() {
    const resposta = await fetch(`${API_URL}/agendamentos`, {
      headers: cabecalhos(),
    });
    await conferirResposta(resposta);
    return resposta.json();
  }

  async function apagarAgendamento(id) {
    const resposta = await fetch(`${API_URL}/agendamentos/${id}`, {
      method: 'DELETE',
      headers: cabecalhos(),
    });
    await conferirResposta(resposta);
  }
  async function enviarContato(dados) {
    const resposta = await fetch(`${API_URL}/contatos`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(dados),
    });
    await conferirResposta(resposta);
    return resposta.json();
  }
  // O que as telas podem usar: Api.carregarProdutos(), Api.criarProduto()...
  return {
    carregarProdutos, criarProduto, atualizarProduto, apagarProduto,
    criarPedido, listarPedidos, apagarPedido,
    criarAgendamento, listarAgendamentos, apagarAgendamento, enviarContato,
  };
})();
