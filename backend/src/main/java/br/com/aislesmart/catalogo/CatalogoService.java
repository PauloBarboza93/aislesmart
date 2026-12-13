package br.com.aislesmart.catalogo;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
     * Lista de produtos, uma página por vez (HU-01; 04, seção 4.2).
     * categoriaId é opcional: pode ser uma subcategoria ou um grupo; com um grupo,
     * entram os produtos de todas as subcategorias dele.
     */
    @Transactional(readOnly = true)
    public Page<ProdutoResumoDTO> listarProdutos(Long categoriaId, Pageable pagina) {
        // Ordem sempre por nome (04, C07): um "sort" enviado na URL é ignorado.
        // O id desempata dois nomes iguais, para um produto não pular de uma página para outra.
        Pageable porNome = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), Sort.by("nome", "id"));

        Page<Produto> produtos;
        if (categoriaId == null) {
            produtos = produtoRepository.findAll(porNome);
        } else {
            produtos = produtoRepository.findByCategoriaIdIn(idsParaFiltrar(categoriaId), porNome);
        }
        return produtos.map(ProdutoResumoDTO::de);
    }

    // Subcategoria: só ela. Grupo: todas as subcategorias dele.
    private List<Long> idsParaFiltrar(Long categoriaId) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ErroDeNegocioException(CodigoErro.CATEGORIA_NAO_ENCONTRADA,
                        "Categoria " + categoriaId + " não encontrada."));
        if (!categoria.isGrupo()) {
            return List.of(categoria.getId());
        }
        return categoriaRepository.findByCategoriaPaiId(categoria.getId()).stream()
                .map(Categoria::getId)
                .toList();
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
