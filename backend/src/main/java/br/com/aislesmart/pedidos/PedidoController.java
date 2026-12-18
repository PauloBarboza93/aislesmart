package br.com.aislesmart.pedidos;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints dos pedidos (04, seção 6). Só recebe a requisição e chama o
 * PedidosService; as regras ficam no Service.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidosService pedidosService;

    PedidoController(PedidosService pedidosService) {
        this.pedidosService = pedidosService;
    }

    /**
     * POST /api/pedidos: fecha o carrinho e cria o pedido (04, seção 6.1; HU-04). Não tem corpo.
     * Responde 201 Created, com o cabeçalho Location apontando para o pedido novo.
     * Erros: 409 CARRINHO_VAZIO e 409 ESTOQUE_INSUFICIENTE (com a lista "itens").
     */
    @PostMapping
    public ResponseEntity<PedidoDetalheDTO> fechar() {
        PedidoDetalheDTO pedido = pedidosService.fecharPedido();
        return ResponseEntity.created(URI.create("/api/pedidos/" + pedido.id())).body(pedido);
    }

    /** GET /api/pedidos: os pedidos do usuário, do mais novo para o mais antigo (04, seção 6.2). */
    @GetMapping
    public List<PedidoResumoDTO> listar() {
        return pedidosService.listarPedidos();
    }

    /**
     * GET /api/pedidos/{id}: detalhe do pedido (04, seção 6.3; HU-04 e HU-09).
     * Erros: 400 VALIDACAO (id que não é número) e 404 PEDIDO_NAO_ENCONTRADO.
     */
    @GetMapping("/{id}")
    public PedidoDetalheDTO detalhe(@PathVariable Long id) {
        return pedidosService.buscarPedido(id);
    }
}
