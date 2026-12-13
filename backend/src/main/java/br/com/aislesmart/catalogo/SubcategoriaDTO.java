package br.com.aislesmart.catalogo;

/**
 * Subcategoria dentro de um grupo, no GET /api/categorias (04, seção 4.1).
 * Exemplo: { "id": 7, "nome": "Café" }.
 */
public record SubcategoriaDTO(Long id, String nome) {
}
