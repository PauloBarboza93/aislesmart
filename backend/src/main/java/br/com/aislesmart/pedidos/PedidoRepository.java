package br.com.aislesmart.pedidos;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca pedidos no banco. Sem "public" de propósito: só o pacote pedidos
 * usa este Repository (02, seção 3; AGENTS.md).
 */
interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
