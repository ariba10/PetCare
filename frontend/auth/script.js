// ============================================
// PetCare - auth/script.js (tela Entrar / Criar conta)
// ANTES: a lista de usuarios ficava no navegador (localStorage).
// AGORA: quem confere o e-mail e a senha e o BACK END (a portaria):
//   Entrar      -> POST /auth/login    (devolve o cracha = token)
//   Criar conta -> POST /auth/register (todo cadastro nasce COMPRADOR)
// ============================================

// Endereco da RECEPCAO do back end (porta 8080)
const AUTH_URL = 'http://localhost:8080/auth';

// ============================================
// LER A MENSAGEM DE ERRO que o back end manda (campo "message")
// ============================================
async function lerMensagem(resposta) {
  try {
    const corpo = await resposta.json();
    return corpo.message || '';
  } catch (e) {
    return ''; // resposta sem corpo
  }
}

// ============================================
// CADASTRAR (botao "Cadastrar")
// ============================================
async function fazerCadastro() {
  let nome = document.getElementById('cadNome').value;
  let email = document.getElementById('cadEmail').value;
  let senha = document.getElementById('cadSenha').value;
  let msg = document.getElementById('msgCadastro');

  // Validar campos (o back end confere de novo: @NotBlank, @Email, @Size)
  if (nome == '' || email == '' || senha == '') {
    msg.innerHTML = 'Preencha todos os campos!';
    msg.className = 'mensagem erro';
    return;
  }

  if (senha.length < 3) {
    msg.innerHTML = 'Senha deve ter 3+ caracteres!';
    msg.className = 'mensagem erro';
    return;
  }

  let resposta;
  try {
    // O envelope do RegisterDTO: nome, login (o e-mail) e senha. SEM perfil.
    resposta = await fetch(`${AUTH_URL}/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' }, // "vai JSON no corpo"
      body: JSON.stringify({ nome: nome, login: email, senha: senha }),
    });
  } catch (e) {
    // O fetch nem chegou ao back end: ele esta desligado
    msg.innerHTML = 'Sem conexão com o servidor. O back end está ligado?';
    msg.className = 'mensagem erro';
    return;
  }

  // 400: e-mail repetido ("Este login já está em uso!") ou e-mail invalido
  if (!resposta.ok) {
    const texto = await lerMensagem(resposta);
    msg.innerHTML = texto.includes('em uso')
      ? 'E-mail já cadastrado!'
      : 'Confira os dados: e-mail válido e senha com 3+ caracteres.';
    msg.className = 'mensagem erro';
    return;
  }

  // 201: a conta foi gravada no banco (senha embaralhada com BCrypt)
  msg.innerHTML = 'Cadastro realizado! Faça login.';
  msg.className = 'mensagem sucesso';

  // Limpar campos
  document.getElementById('cadNome').value = '';
  document.getElementById('cadEmail').value = '';
  document.getElementById('cadSenha').value = '';

  // Voltar para tela de login
  setTimeout(function () {
    mostrarTelaLogin();
    msg.innerHTML = '';
  }, 1500);
}

// ============================================
// LOGIN (botao "Entrar")
// ============================================
async function fazerLogin() {
  let email = document.getElementById('loginEmail').value;
  let senha = document.getElementById('loginSenha').value;
  let msg = document.getElementById('msgLogin');

  if (email == '' || senha == '') {
    msg.innerHTML = 'Digite e-mail e senha!';
    msg.className = 'mensagem erro';
    return;
  }

  let resposta;
  try {
    // O envelope do LoginDTO: login (o e-mail) e senha
    resposta = await fetch(`${AUTH_URL}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ login: email, senha: senha }),
    });
  } catch (e) {
    msg.innerHTML = 'Sem conexão com o servidor. O back end está ligado?';
    msg.className = 'mensagem erro';
    return;
  }

  // Senha errada ou e-mail que nao existe: a portaria responde 403
  if (!resposta.ok) {
    msg.innerHTML = 'E-mail ou senha incorretos!';
    msg.className = 'mensagem erro';
    return;
  }

  // 200: chegou o TokenDTO { token, nome, role }
  const dados = await resposta.json();

  // Guarda no MESMO lugar e no MESMO formato que o site ja le
  // (js/main.js mostra o nome e o link do admin; admin/admin.html confere isAdmin)
  // + o CRACHA (token), que o api.js vai mostrar nos pedidos protegidos
  const usuario = {
    nome: dados.nome,
    email: email,
    role: dados.role,                // "ADMIN", "VENDEDOR" ou "COMPRADOR"
    isAdmin: dados.role === 'ADMIN', // o site antigo usa isAdmin
    token: dados.token,              // o cracha (vale 2 horas)
  };
  localStorage.setItem('usuarioLogado', JSON.stringify(usuario));

  msg.innerHTML = 'Login realizado! Redirecionando...';
  msg.className = 'mensagem sucesso';

  // Voltar para página inicial
  setTimeout(function () {
    window.location.href = '../index.html';
  }, 1000);
}

// ============================================
// TROCAR TELA
// ============================================
function mostrarTelaCadastro() {
  document.getElementById('telaLogin').classList.add('hidden');
  document.getElementById('telaCadastro').classList.remove('hidden');
  document.getElementById('msgLogin').innerHTML = '';
  document.getElementById('msgCadastro').innerHTML = '';
}

function mostrarTelaLogin() {
  document.getElementById('telaCadastro').classList.add('hidden');
  document.getElementById('telaLogin').classList.remove('hidden');
  document.getElementById('msgLogin').innerHTML = '';
  document.getElementById('msgCadastro').innerHTML = '';
  document.getElementById('loginEmail').value = '';
  document.getElementById('loginSenha').value = '';
}
