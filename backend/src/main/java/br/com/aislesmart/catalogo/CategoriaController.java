package br.com.aislesmart.catalogo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint das categorias (04, seção 4.1). Só recebe a requisição e chama o CatalogoService.
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CatalogoService catalogoService;

    CategoriaController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    /** GET /api/categorias: grupos com as subcategorias, para o menu de filtros (HU-01). */
    @GetMapping
    public List<GrupoCategoriaDTO> listar() {
        return catalogoService.listarCategorias();
    }
}
