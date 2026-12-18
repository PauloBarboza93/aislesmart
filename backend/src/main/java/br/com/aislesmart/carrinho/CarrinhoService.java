package br.com.aislesmart.carrinho;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.aislesmart.catalogo.CatalogoService;
import br.com.aislesmart.compartilhado.CodigoErro;
import br.com.aislesmart.compartilhado.ErroDeNegocioException;
import br.com.aislesmart.compartilhado.UsuarioAtual;

/**
 * Regras do carrinho (HU-03; 04, seção 5). O carrinho é sempre o do usuário atual (C03).
 * Nome, preço e estoque vêm do CatalogoService: o carrinho nunca lê as tabelas do catálogo (03, seção 4.5).
 */
@Service
public class CarrinhoService {

    // Carrinho vazio: total 0.00, com duas casas (04, C05).
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private final CarrinhoRepository carrinhoRepository;
    private final CatalogoService catalogoService;
    private final UsuarioAtual usuarioAtual;

    CarrinhoService(CarrinhoRepository carrinhoRepository, CatalogoService catalogoService,
            UsuarioAtual usuarioAtual) {
        this.carrinhoRepository = carrinhoRepository;
        this.catalogoService = catalogoService;
        this.usuarioAtual = usuarioAtual;
    }

    /**
     * GET /api/carrinho (04, seção 5.1). Nunca dá 404: se o usuário ainda não tem
     * carrinho, ele é criado agora. Por isso a transação não é readOnly.
     */
    @Transactional
    public CarrinhoDTO verCarrinho() {
        return montarResposta(carrinhoDoUsuario());
    }

    /**
     * POST /api/carrinho/itens (04, seção 5.2; HU-03 e HU-08).
     * Confere o estoque com a soma (o que já está no carrinho + o novo) antes de mudar
     * qualquer coisa. Se der erro, nada é gravado: a exceção desfaz a transação inteira.
     */
    @Transactional
    public CarrinhoDTO adicionarItem(Long produtoId, int quantidade) {
        Carrinho carrinho = carrinhoDoUsuario();
        int quantidadeFinal = carrinho.quantidadeDo(produtoId) + quantidade;
        catalogoService.conferirEstoque(produtoId, quantidadeFinal);
        carrinho.adicionar(produtoId, quantidade);
        return montarResposta(carrinho);
    }

    /**
     * PUT /api/carrinho/itens/{produtoId} (04, seção 5.3): define a quantidade exata de um item
     * que já está no carrinho (o seletor "- 2 +" da tela).
     * Erros: 404 ITEM_NAO_ENCONTRADO (produto fora do carrinho) e 409 do estoque.
     */
    @Transactional
    public CarrinhoDTO alterarQuantidade(Long produtoId, int quantidade) {
        Carrinho carrinho = carrinhoDoUsuario();
        if (!carrinho.contem(produtoId)) {
            throw new ErroDeNegocioException(CodigoErro.ITEM_NAO_ENCONTRADO,
                    "O produto " + produtoId + " não está no carrinho.");
        }
        catalogoService.conferirEstoque(produtoId, quantidade);
        carrinho.definirQuantidade(produtoId, quantidade);
        return montarResposta(carrinho);
    }

    /**
     * DELETE /api/carrinho/itens/{produtoId} (04, seção 5.4). Se o produto existe mas não está
     * no carrinho, responde 200 do mesmo jeito: o resultado final é o mesmo (o item não está lá).
     * Erro: 404 PRODUTO_NAO_ENCONTRADO só se o produto não existir.
     */
    @Transactional
    public CarrinhoDTO removerItem(Long produtoId) {
        // Só para conferir que o produto existe: lança 404 PRODUTO_NAO_ENCONTRADO se não existir.
        catalogoService.buscarProduto(produtoId);
        Carrinho carrinho = carrinhoDoUsuario();
        carrinho.remover(produtoId);
        return montarResposta(carrinho);
    }

    /**
     * Esvazia o carrinho do usuário atual. Usado pelo pedido, dentro da transação dele
     * (04, seção 6.1, passo 5): se o pedido falhar, o carrinho volta como estava.
     */
    @Transactional
    public void esvaziarCarrinho() {
        carrinhoDoUsuario().esvaziar();
    }

    // Busca o carrinho do usuário atual; se não existir, cria um vazio.
    private Carrinho carrinhoDoUsuario() {
        Long usuarioId = usuarioAtual.id();
        return carrinhoRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> carrinhoRepository.save(new Carrinho(usuarioId)));
    }

    // Monta a resposta com o preço e o estoque de agora, e soma tudo no back-end (C10).
    private CarrinhoDTO montarResposta(Carrinho carrinho) {
        List<ItemCarrinhoDTO> itens = carrinho.getItens().stream()
                .map(item -> ItemCarrinhoDTO.de(item, catalogoService.buscarProduto(item.getProdutoId())))
                .toList();

        int quantidadeTotalItens = itens.stream().mapToInt(ItemCarrinhoDTO::quantidade).sum();
        BigDecimal total = itens.stream()
                .map(ItemCarrinhoDTO::subtotal)
                .reduce(ZERO, BigDecimal::add);

        return new CarrinhoDTO(itens, quantidadeTotalItens, total, carrinho.getAtualizadoEm());
    }
}
