package br.com.aislesmart.pedidos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Um pedido na lista "Meus pedidos" (04, seção 6.2), sem os itens.
 * quantidadeItens é a soma das quantidades, igual ao número do ícone do carrinho.
 */
public record PedidoResumoDTO(
        Long id,
        StatusPedido status,
        BigDecimal total,
        int quantidadeItens,
        OffsetDateTime criadoEm) {

    static PedidoResumoDTO de(Pedido pedido) {
        int quantidadeItens = pedido.getItens().stream().mapToInt(ItemPedido::getQuantidade).sum();
        return new PedidoResumoDTO(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getTotal(),
                quantidadeItens,
                pedido.getCriadoEm());
    }
}
