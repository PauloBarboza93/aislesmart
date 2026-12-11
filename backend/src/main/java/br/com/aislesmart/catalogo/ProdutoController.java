package br.com.aislesmart.catalogo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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

    /** GET /api/produtos/{id}: detalhe do produto (HU-02). Erros: 400 VALIDACAO e 404 PRODUTO_NAO_ENCONTRADO. */
    @GetMapping("/{id}")
    public ProdutoDetalheDTO detalhar(@PathVariable Long id) {
        return catalogoService.buscarProduto(id);
    }
}
