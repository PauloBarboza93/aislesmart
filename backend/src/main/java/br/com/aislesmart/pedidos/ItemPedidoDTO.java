package br.com.aislesmart.pedidos;

import java.math.BigDecimal;

/**
 * Um item no detalhe do pedido (04, seção 6.3).
 * nomeProduto e precoUnitario são os valores copiados na compra (D09); subtotal = preço x quantidade.
 */
public record ItemPedidoDTO(
        Long produtoId,
        String nomeProduto,
        BigDecimal precoUnitario,
        int quantidade,
        BigDecimal subtotal) {

    static ItemPedidoDTO de(ItemPedido item) {
        BigDecimal subtotal = item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));
        return new ItemPedidoDTO(
                item.getProdutoId(),
                item.getNomeProduto(),
                item.getPrecoUnitario(),
                item.getQuantidade(),
                subtotal);
    }
}
