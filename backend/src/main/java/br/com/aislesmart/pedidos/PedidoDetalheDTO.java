package br.com.aislesmart.pedidos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Detalhe de um pedido (04, seção 6.3; HU-04 e HU-09).
 * O total é o gravado no pedido, e não uma conta feita agora (D09).
 */
public record PedidoDetalheDTO(
        Long id,
        StatusPedido status,
        BigDecimal total,
        OffsetDateTime criadoEm,
        OffsetDateTime statusAtualizadoEm,
        List<ItemPedidoDTO> itens) {

    static PedidoDetalheDTO de(Pedido pedido) {
        return new PedidoDetalheDTO(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getTotal(),
                pedido.getCriadoEm(),
                pedido.getStatusAtualizadoEm(),
                pedido.getItens().stream().map(ItemPedidoDTO::de).toList());
    }
}
