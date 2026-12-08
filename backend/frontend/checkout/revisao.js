// revisao.js

document.addEventListener('DOMContentLoaded', function () {

    const entrega = JSON.parse(localStorage.getItem('petcare_entrega') || '{}');
    const pagamento = JSON.parse(localStorage.getItem('petcare_pagamento') || '{}');

    // Monta texto de entrega
    let textoEntrega = 'Endereço não informado';

    if (entrega.rua) {
        const partes = [entrega.rua];
        if (entrega.numero) partes[0] += `, ${entrega.numero}`;
        if (entrega.complemento) partes.push(entrega.complemento);
        if (entrega.bairro) partes.push(entrega.bairro);
        if (entrega.cidade) partes.push(entrega.cidade);
        if (entrega.estado) partes.push(entrega.estado);
        if (entrega.cep) partes.push(`CEP ${entrega.cep}`);
        textoEntrega = partes.join(' – ');
    }

    // Monta texto de pagamento
    const textoPagamento = pagamento.descricao || 'Não informado';

    // Injeta no HTML
    const itemEntrega = document.getElementById('info-entrega');
    const itemPagamento = document.getElementById('info-pagamento');

    if (itemEntrega) itemEntrega.textContent = textoEntrega;
    if (itemPagamento) itemPagamento.textContent = textoPagamento;
});

// Confirmar pedido: agora quem GRAVA o pedido e o BACK END (POST /api/pedidos).
// "async" porque precisa ESPERAR a resposta do back end antes de seguir.
async function confirmarPedido() {
    // Comprar exige LOGIN (resposta 2 do professor): sem cracha, a portaria
    // responderia 403. Melhor avisar e levar para a tela Entrar.
    // (O carrinho continua guardado: depois do login, e so voltar ao carrinho.)
    const usuario = JSON.parse(localStorage.getItem('usuarioLogado') || 'null');
    if (!usuario || !usuario.token) {
        alert('Para finalizar a compra, entre na sua conta.');
        window.location.href = '../auth/login.html';
        return;
    }

    const pagamento = JSON.parse(localStorage.getItem('petcare_pagamento') || '{}');
    const carrinho = JSON.parse(localStorage.getItem('petcare_carrinho') || '[]');

    // Sem itens nao existe pedido (o back end tambem recusa: @NotEmpty)
    if (carrinho.length === 0) {
        alert('Seu carrinho está vazio.');
        return;
    }

    // O endereco em texto: o mesmo que a tela ja mostra no quadro de entrega
    const quadroEntrega = document.getElementById('info-entrega');
    const endereco = quadroEntrega ? quadroEntrega.textContent : 'Endereço não informado';

    // O ENVELOPE que o back end espera (PedidoRequestDTO).
    // So vai o id e a quantidade de cada item: o PRECO vem do banco.
    // NAO vai o comprador: o back end descobre pelo CRACHA (o api.js manda o token)
    const pedido = {
        endereco: endereco,
        formaPagamento: pagamento.descricao || 'Não informado',
        itens: carrinho.map(item => ({
            produtoId: item.id,          // o id do produto no BANCO
            quantidade: item.qtd || 1,
        })),
    };

    try {
        // Manda ao back end e ESPERA o pedido gravado (com o numero oficial)
        const gravado = await Api.criarPedido(pedido);

        // A tela de confirmacao mostra este numero (PET-000001...)
        localStorage.setItem('petcare_numero_pedido', gravado.numero);
        // Boleto simulado: o codigo vem do BACK END (so existe quando o pagamento e boleto)
        if (gravado.codigoBoleto) localStorage.setItem('petcare_codigo_boleto', gravado.codigoBoleto);
        else localStorage.removeItem('petcare_codigo_boleto');
        localStorage.removeItem('petcare_carrinho'); // compra feita: esvazia o carrinho
        window.location.href = 'confirmacao.html';
    } catch (erro) {
        // Ex.: "Erro 409: Estoque insuficiente..." -> o carrinho NAO e apagado
        alert('Não foi possível concluir o pedido.\n' + erro.message);
    }
}
