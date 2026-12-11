package br.com.aislesmart.catalogo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.aislesmart.compartilhado.CodigoErro;
import br.com.aislesmart.compartilhado.ErroDeNegocioException;

/**
 * Porta de entrada pública do catálogo (02, seção 3): o ProdutoController e, mais
 * tarde, os módulos carrinho, pedidos e as ferramentas do assistente usam esta classe,
 * nunca o ProdutoRepository.
 */
@Service
public class CatalogoService {

    private final ProdutoRepository produtoRepository;

    // O Spring entrega o Repository pronto (injeção pelo construtor).
    CatalogoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    /**
     * Detalhe do produto (HU-02).
     * readOnly = true: só leitura. A transação fica aberta até o DTO ficar pronto,
     * porque a categoria e os alergênicos são buscados no banco só quando o código
     * pede (LAZY) e o open-in-view está desligado.
     */
    @Transactional(readOnly = true)
    public ProdutoDetalheDTO buscarProduto(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ErroDeNegocioException(CodigoErro.PRODUTO_NAO_ENCONTRADO,
                        "Produto " + id + " não encontrado."));
        return ProdutoDetalheDTO.de(produto);
    }
}
