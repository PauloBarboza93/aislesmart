package br.com.aislesmart.pedidos;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lê os 4 pedidos do seed (V3) para conferir que as entidades de pedido
 * leem certo o status, o dinheiro e os itens copiados (D09).
 * Precisa do banco ligado (docker compose up -d). Só lê, não grava nada.
 */
@SpringBootTest
@Transactional
class PedidoRepositoryTest {

    @Autowired
    private PedidoRepository pedidoRepository;

    private Pedido buscarPeloStatus(StatusPedido status) {
        return pedidoRepository.findAll().stream()
                .filter(pedido -> pedido.getStatus() == status)
                .findFirst()
                .orElseThrow();
    }

    @Test
    void leOStatusDosPedidosDoSeed() {
        // Os testes do POST (mais adiante) gravam pedidos RECEBIDO, mas desfazem no fim.
        assertThat(pedidoRepository.findAll())
                .extracting(Pedido::getStatus)
                .contains(StatusPedido.ENTREGUE, StatusPedido.CANCELADO,
                        StatusPedido.SAIU_PARA_ENTREGA, StatusPedido.EM_SEPARACAO);
    }

    @Test
    void leOsItensComNomeEPrecoCopiados() {
        Pedido pedido = buscarPeloStatus(StatusPedido.EM_SEPARACAO);

        assertThat(pedido.getTotal()).isEqualByComparingTo(new BigDecimal("51.88"));
        assertThat(pedido.getItens())
                .extracting(item -> item.getNomeProduto() + " x" + item.getQuantidade()
                        + " a " + item.getPrecoUnitario())
                .containsExactlyInAnyOrder(
                        "Café em Grãos Torra Média x1 a 38.90",
                        "Leite Sem Lactose x2 a 6.49");
    }
}
