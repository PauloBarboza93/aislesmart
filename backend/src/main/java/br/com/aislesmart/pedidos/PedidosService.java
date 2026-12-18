package br.com.aislesmart.pedidos;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.aislesmart.compartilhado.CodigoErro;
import br.com.aislesmart.compartilhado.ErroDeNegocioException;
import br.com.aislesmart.compartilhado.UsuarioAtual;

/**
 * Regras dos pedidos (HU-04 e HU-09; 04, seção 6). Os pedidos são sempre os do usuário atual (C03).
 * O nome no plural segue o 03 (D11) e o 04 (C13).
 */
@Service
public class PedidosService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioAtual usuarioAtual;

    PedidosService(PedidoRepository pedidoRepository, UsuarioAtual usuarioAtual) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioAtual = usuarioAtual;
    }

    /**
     * GET /api/pedidos (04, seção 6.2): do mais novo para o mais antigo, sem páginas.
     * readOnly: só lê. A transação também deixa ler os itens (LAZY) para somar as quantidades.
     */
    @Transactional(readOnly = true)
    public List<PedidoResumoDTO> listarPedidos() {
        return pedidoRepository.findByUsuarioIdOrderByCriadoEmDescIdDesc(usuarioAtual.id()).stream()
                .map(PedidoResumoDTO::de)
                .toList();
    }

    /**
     * GET /api/pedidos/{id} (04, seção 6.3).
     * Erro: 404 PEDIDO_NAO_ENCONTRADO, tanto para pedido que não existe quanto para pedido
     * de outro usuário (C12): a resposta não revela que o pedido existe.
     */
    @Transactional(readOnly = true)
    public PedidoDetalheDTO buscarPedido(Long id) {
        Pedido pedido = pedidoRepository.findByIdAndUsuarioId(id, usuarioAtual.id())
                .orElseThrow(() -> new ErroDeNegocioException(CodigoErro.PEDIDO_NAO_ENCONTRADO,
                        "Pedido " + id + " não encontrado."));
        return PedidoDetalheDTO.de(pedido);
    }
}
