package br.com.aislesmart.pedidos;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.aislesmart.carrinho.CarrinhoDTO;
import br.com.aislesmart.carrinho.CarrinhoService;
import br.com.aislesmart.carrinho.ItemCarrinhoDTO;
import br.com.aislesmart.catalogo.CatalogoService;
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
    private final CarrinhoService carrinhoService;
    private final CatalogoService catalogoService;
    private final UsuarioAtual usuarioAtual;

    PedidosService(PedidoRepository pedidoRepository, CarrinhoService carrinhoService,
            CatalogoService catalogoService, UsuarioAtual usuarioAtual) {
        this.pedidoRepository = pedidoRepository;
        this.carrinhoService = carrinhoService;
        this.catalogoService = catalogoService;
        this.usuarioAtual = usuarioAtual;
    }

    /**
     * POST /api/pedidos (04, seção 6.1; HU-04): fecha o carrinho e cria o pedido simulado.
     * Tudo numa transação só (tudo ou nada): se qualquer passo lançar exceção, nada fica gravado,
     * o estoque não muda e o carrinho fica como estava.
     * Erros: 409 CARRINHO_VAZIO e 409 ESTOQUE_INSUFICIENTE (com a lista "itens").
     */
    @Transactional
    public PedidoDetalheDTO fecharPedido() {
        // Os itens com o nome, o preço e o estoque de agora, lidos pelo CarrinhoService.
        CarrinhoDTO carrinho = carrinhoService.verCarrinho();

        // 1. Carrinho vazio.
        if (carrinho.itens().isEmpty()) {
            throw new ErroDeNegocioException(CodigoErro.CARRINHO_VAZIO, "O carrinho está vazio.");
        }

        // 2. Estoque de TODOS os itens: junta todos os problemas numa resposta só.
        // Produto zerado entra na mesma lista, com estoqueDisponivel 0 (decisão de 17/12).
        List<Map<String, Object>> semEstoque = carrinho.itens().stream()
                .filter(item -> item.quantidade() > item.estoqueDisponivel())
                .map(PedidosService::faltaDeEstoque)
                .toList();
        if (!semEstoque.isEmpty()) {
            throw new ErroDeNegocioException(CodigoErro.ESTOQUE_INSUFICIENTE,
                    "Alguns itens não têm estoque suficiente.", Map.of("itens", semEstoque));
        }

        // 3. Cria o pedido RECEBIDO, copiando nome e preço de agora (D09).
        Pedido pedido = new Pedido(usuarioAtual.id());
        for (ItemCarrinhoDTO item : carrinho.itens()) {
            pedido.adicionarItem(item.produtoId(), item.nome(), item.precoUnitario(), item.quantidade());
        }
        pedidoRepository.save(pedido);

        // 4. Baixa o estoque de cada produto, pelo catálogo (o pedido não mexe na tabela produto).
        for (ItemCarrinhoDTO item : carrinho.itens()) {
            catalogoService.baixarEstoque(item.produtoId(), item.quantidade());
        }

        // 5. Esvazia o carrinho.
        carrinhoService.esvaziarCarrinho();

        return PedidoDetalheDTO.de(pedido);
    }

    // Um item da lista do erro: { "produtoId": 12, "estoqueDisponivel": 1 }, nesta ordem.
    private static Map<String, Object> faltaDeEstoque(ItemCarrinhoDTO item) {
        Map<String, Object> falta = new LinkedHashMap<>();
        falta.put("produtoId", item.produtoId());
        falta.put("estoqueDisponivel", item.estoqueDisponivel());
        return falta;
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
