// resumo.js — faz a conta do quadro "Resumo" (Subtotal, Frete, Total) do checkout.
// Usado por: checkout.html, entrega.html, pagamento.html e revisao.html.
// A regra do frete é a MESMA do back end (PedidoService): R$ 15,90; grátis a partir de R$ 200.

document.addEventListener('DOMContentLoaded', function () {   // espera a página terminar de carregar
  let subtotal = 0;

  // Lê o carrinho guardado no navegador e soma preço × quantidade de cada item
  try {
    const carrinho = JSON.parse(localStorage.getItem('petcare_carrinho') || '[]');
    carrinho.forEach(function (item) {
      subtotal += item.preco * (item.qtd || 1);
    });
  } catch (e) {
    subtotal = 0;   // carrinho com defeito → mostra zero em vez de travar a tela
  }

  const frete = subtotal >= 200 ? 0 : 15.90;   // condição ? se sim : se não (mesma regra do PedidoService)
  const total = subtotal + frete;

  // Transforma 95.8 em "R$ 95,80"
  function emReais(valor) {
    return 'R$ ' + valor.toFixed(2).replace('.', ',');
  }

  // Procura na tela os lugares marcados com id (a tela que não tiver o lugar é pulada)
  const elSubtotal = document.getElementById('resumo-subtotal');
  const elFrete = document.getElementById('resumo-frete');
  const elTotal = document.getElementById('resumo-total');
  const elBoleto = document.getElementById('resumo-total-boleto');   // só existe no pagamento.html

  if (elSubtotal) elSubtotal.textContent = emReais(subtotal);
  if (elFrete) elFrete.textContent = frete === 0 ? 'GRÁTIS' : emReais(frete);
  if (elTotal) elTotal.textContent = emReais(total);
  if (elBoleto) elBoleto.textContent = emReais(total);
});
