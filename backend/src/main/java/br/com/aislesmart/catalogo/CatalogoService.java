package br.com.aislesmart.catalogo;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
     * Confere se há estoque para a quantidade desejada (HU-03; 03, seção 4.3).
     * Usado pelo carrinho e, mais tarde, pelo pedido e pelas ferramentas do assistente.
     * Não altera nada: só lança o erro certo quando não dá.
     * Erros: 404 PRODUTO_NAO_ENCONTRADO, 409 PRODUTO_INDISPONIVEL (estoque zero)
     * e 409 ESTOQUE_INSUFICIENTE (com produtoId e estoqueDisponivel; 04, seção 3.3).
     */
    @Transactional(readOnly = true)
    public void conferirEstoque(Long produtoId, int quantidadeDesejada) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ErroDeNegocioException(CodigoErro.PRODUTO_NAO_ENCONTRADO,
                        "Produto " + produtoId + " não encontrado."));

        if (!produto.isDisponivel()) {
            throw new ErroDeNegocioException(CodigoErro.PRODUTO_INDISPONIVEL,
                    produto.getNome() + " está indisponível no momento.");
        }
        if (quantidadeDesejada > produto.getEstoque()) {
            int estoque = produto.getEstoque();
            String unidades = estoque == 1 ? "1 unidade" : estoque + " unidades";
            throw new ErroDeNegocioException(CodigoErro.ESTOQUE_INSUFICIENTE,
                    "Só há " + unidades + " de " + produto.getNome() + " em estoque.",
                    Map.of("produtoId", produtoId, "estoqueDisponivel", estoque));
        }
    }

    // Tamanho máximo do texto da busca (04, seção 4.2).
    private static final int TAMANHO_MAXIMO_BUSCA = 60;

    /**
     * Lista de produtos, uma página por vez (HU-01; 04, seção 4.2).
     * busca é opcional: procura no nome e na marca, sem acento (C17).
     * categoriaId é opcional: pode ser uma subcategoria ou um grupo; com um grupo,
     * entram os produtos de todas as subcategorias dele. Os dois filtros podem vir juntos.
     */
    /**
     * Baixa o estoque de um produto vendido (HU-04; 03, seção 4.4). Usado só pelo pedido,
     * dentro da transação dele: se algo falhar depois, a baixa também é desfeita.
     * Não precisa chamar save: o JPA grava sozinho a mudança no fim da transação.
     */
    @Transactional
    public void baixarEstoque(Long produtoId, int quantidade) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ErroDeNegocioException(CodigoErro.PRODUTO_NAO_ENCONTRADO,
                        "Produto " + produtoId + " não encontrado."));
        produto.baixarEstoque(quantidade);
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResumoDTO> listarProdutos(String busca, Long categoriaId, Pageable pagina) {
        String texto = textoDaBusca(busca);

        // A ordem por nome já está escrita na consulta (04, C07): um "sort" enviado na URL é ignorado.
        Pageable semOrdem = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize());

        Page<Produto> produtos;
        if (categoriaId == null) {
            produtos = produtoRepository.buscar(texto, semOrdem);
        } else {
            produtos = produtoRepository.buscarNasCategorias(texto, idsParaFiltrar(categoriaId), semOrdem);
        }
        return produtos.map(ProdutoResumoDTO::de);
    }

    // Sem busca, o texto vazio deixa todos os produtos entrarem. Espaços nas pontas são ignorados.
    private String textoDaBusca(String busca) {
        if (busca == null) {
            return "";
        }
        String texto = busca.strip();
        if (texto.length() > TAMANHO_MAXIMO_BUSCA) {
            throw new ErroDeNegocioException(CodigoErro.VALIDACAO,
                    "A busca pode ter no máximo " + TAMANHO_MAXIMO_BUSCA + " caracteres.");
        }
        return texto;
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
