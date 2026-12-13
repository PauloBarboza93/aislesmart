package br.com.aislesmart.catalogo;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.aislesmart.compartilhado.CodigoErro;
import br.com.aislesmart.compartilhado.ErroDeNegocioException;

/**
 * Porta de entrada pública do catálogo (02, seção 3): os Controllers do catálogo e, mais
 * tarde, os módulos carrinho, pedidos e as ferramentas do assistente usam esta classe,
 * nunca os Repositories.
 */
@Service
public class CatalogoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    // O Spring entrega os Repositories prontos (injeção pelo construtor).
    CatalogoService(ProdutoRepository produtoRepository, CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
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

    /**
     * Grupos com as subcategorias, em ordem alfabética (HU-01; 04, seção 4.1).
     * São só 21 categorias, então o código lê todas de uma vez e monta os grupos em Java.
     */
    @Transactional(readOnly = true)
    public List<GrupoCategoriaDTO> listarCategorias() {
        List<Categoria> todas = categoriaRepository.findAll();

        // Ordem de dicionário em português: "Águas" fica junto do "A", e não depois do "Z".
        Collator portugues = Collator.getInstance(Locale.of("pt", "BR"));
        Comparator<Categoria> porNome = Comparator.comparing(Categoria::getNome, portugues);

        return todas.stream()
                .filter(Categoria::isGrupo)
                .sorted(porNome)
                .map(grupo -> new GrupoCategoriaDTO(grupo.getId(), grupo.getNome(),
                        todas.stream()
                                .filter(categoria -> !categoria.isGrupo()
                                        && categoria.getCategoriaPai().getId().equals(grupo.getId()))
                                .sorted(porNome)
                                .map(sub -> new SubcategoriaDTO(sub.getId(), sub.getNome()))
                                .toList()))
                .toList();
    }
}
