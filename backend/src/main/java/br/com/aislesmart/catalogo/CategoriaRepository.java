package br.com.aislesmart.catalogo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca categorias no banco. Sem "public" de propósito, como o ProdutoRepository:
 * só o pacote catalogo usa; os outros módulos passam pelo CatalogoService.
 */
interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    /** Subcategorias de um grupo (consulta montada pelo nome do método: "categoria_pai_id = ?"). */
    List<Categoria> findByCategoriaPaiId(Long categoriaPaiId);
}
