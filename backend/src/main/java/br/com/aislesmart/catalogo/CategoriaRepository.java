package br.com.aislesmart.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca categorias no banco. Sem "public" de propósito, como o ProdutoRepository:
 * só o pacote catalogo usa; os outros módulos passam pelo CatalogoService.
 */
interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
