package br.com.aislesmart.catalogo;

import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca produtos no banco. O Spring Data cria a implementação sozinho
 * (findById, findAll, count...).
 *
 * Sem "public" de propósito: só as classes do pacote catalogo enxergam este
 * Repository. Os outros módulos usam o CatalogoService (02, seção 3; AGENTS.md).
 */
interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /**
     * Produtos de uma lista de categorias, uma página por vez.
     * O Spring Data lê o nome do método e monta a consulta:
     * "categoria.id IN (...)", com a ordem e a página que vêm no Pageable.
     */
    Page<Produto> findByCategoriaIdIn(Collection<Long> categoriaIds, Pageable pagina);
}
