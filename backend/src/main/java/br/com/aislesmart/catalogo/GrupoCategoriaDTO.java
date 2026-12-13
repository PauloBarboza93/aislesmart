package br.com.aislesmart.catalogo;

import java.util.List;

/**
 * Grupo grande com as subcategorias dele, no GET /api/categorias (04, seção 4.1).
 * Exemplo: { "id": 1, "nome": "Mercearia", "subcategorias": [ { "id": 6, "nome": "Açúcar e adoçantes" } ] }.
 */
public record GrupoCategoriaDTO(Long id, String nome, List<SubcategoriaDTO> subcategorias) {
}
