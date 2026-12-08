// checkout.js — tela 1 (Identificação): guarda os dados do cliente e vai para a Entrega.
// A conta do quadro "Resumo" (subtotal, frete, total) saiu daqui e mora no resumo.js,
// que é o mesmo arquivo usado pelas 4 telas do checkout.

function avancarParaEntrega() {
    const nome = document.getElementById('nome').value.trim();
    const email = document.getElementById('email').value.trim();
    const cpf = document.getElementById('cpf').value.trim();
    const telefone = document.getElementById('telefone').value.trim();

    if (nome === '' || email === '' || cpf === '') {
        alert('Por favor, preencha todos os campos obrigatórios (*)!');
        return;
    }

    // Salva direto no localStorage, sem depender do Storage do grupo
    const dadosUsuario = { nome, email, cpf, telefone };
    localStorage.setItem('petcare_usuario', JSON.stringify(dadosUsuario));

    window.location.href = 'entrega.html';
}
