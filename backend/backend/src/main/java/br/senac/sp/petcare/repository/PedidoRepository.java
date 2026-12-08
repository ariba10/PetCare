package br.senac.sp.petcare.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.senac.sp.petcare.model.Pedido;

// O arquivista dos pedidos: guarda e busca na tabela "pedido".
// (No site, hoje, a lista de pedidos fica em petcare_pedidos, no localStorage.)
// Os itens NAO precisam de arquivista proprio: vao junto com o pedido (cascade = ALL).
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

}
