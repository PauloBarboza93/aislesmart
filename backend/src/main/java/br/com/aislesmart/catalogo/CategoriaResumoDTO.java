package br.com.aislesmart.catalogo;

/**
 * Categoria como aparece dentro de um produto (04, seções 4.2 e 4.3):
 * a subcategoria e o nome do grupo grande dela.
 * Exemplo: { "id": 7, "nome": "Café", "grupo": "Mercearia" }.
 */
public record CategoriaResumoDTO(Long id, String nome, String grupo) {

    static CategoriaResumoDTO de(Categoria categoria) {
        // O produto sempre fica numa subcategoria, então o pai existe; o teste confere com o seed.
        String grupo = categoria.isGrupo() ? null : categoria.getCategoriaPai().getNome();
        return new CategoriaResumoDTO(categoria.getId(), categoria.getNome(), grupo);
    }
}
