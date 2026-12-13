package br.com.aislesmart.catalogo;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de produtos (04, seção 4). Só recebe a requisição e chama o
 * CatalogoService; as regras ficam no Service.
 */
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final CatalogoService catalogoService;

    ProdutoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    /**
     * GET /api/produtos: lista paginada (HU-01), com busca sem acento e filtro por categoria, os dois opcionais.
     * O Spring monta o Pageable a partir de "page" e "size" na URL; os valores padrão
     * (12 por página, no máximo 48) estão no application.yml.
     * @ParameterObject faz o Swagger UI mostrar "page" e "size" como parâmetros separados
     * e opcionais, como eles são de verdade na URL (sem ele, apareceria um objeto "pagina" obrigatório).
     * Devolve PagedModel, o formato oficial do Spring Data (04, C07).
     * Erros: 400 VALIDACAO (ex.: busca com mais de 60 caracteres) e 404 CATEGORIA_NAO_ENCONTRADA.
     */
    @GetMapping
    public PagedModel<ProdutoResumoDTO> listar(@RequestParam(required = false) String busca,
            @RequestParam(required = false) Long categoriaId, @ParameterObject Pageable pagina) {
        return new PagedModel<>(catalogoService.listarProdutos(busca, categoriaId, pagina));
    }

    /** GET /api/produtos/{id}: detalhe do produto (HU-02). Erros: 400 VALIDACAO e 404 PRODUTO_NAO_ENCONTRADO. */
    @GetMapping("/{id}")
    public ProdutoDetalheDTO detalhar(@PathVariable Long id) {
        return catalogoService.buscarProduto(id);
    }
}
