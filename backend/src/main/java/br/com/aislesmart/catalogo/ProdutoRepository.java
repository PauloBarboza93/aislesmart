package br.com.aislesmart.catalogo;

import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Busca produtos no banco. O Spring Data cria a implementação sozinho
 * (findById, findAll, count...).
 *
 * Sem "public" de propósito: só as classes do pacote catalogo enxergam este
 * Repository. Os outros módulos usam o CatalogoService (02, seção 3; AGENTS.md).
 */
interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /**
     * Busca sem acento e sem diferença de maiúsculas, no nome e na marca (04, C17).
     * unaccent() é uma função do PostgreSQL (extensão ligada no V1): "Café" vira "Cafe".
     * Com texto vazio, o padrão vira '%%' e todos os produtos entram.
     */
    String FILTRO_TEXTO = """
            (unaccent(lower(p.nome)) LIKE '%' || unaccent(lower(:texto)) || '%'
             OR unaccent(lower(p.marca)) LIKE '%' || unaccent(lower(:texto)) || '%')
            """;

    String FILTRO_CATEGORIAS = " AND p.categoria_id IN (:categoriaIds) ";

    // Ordem sempre por nome; o id desempata nomes iguais (04, C07).
    String ORDEM = " ORDER BY p.nome, p.id";

    /**
     * Lista de produtos com a busca, uma página por vez.
     * nativeQuery = true: a consulta é SQL do PostgreSQL, escrita à mão, porque usa unaccent().
     * countQuery: conta o total de produtos encontrados, para o "totalElements" da página.
     */
    @Query(value = "SELECT p.* FROM produto p WHERE " + FILTRO_TEXTO + ORDEM,
            countQuery = "SELECT count(*) FROM produto p WHERE " + FILTRO_TEXTO,
            nativeQuery = true)
    Page<Produto> buscar(@Param("texto") String texto, Pageable pagina);

    /** O mesmo, só dentro de uma lista de categorias (uma subcategoria, ou as de um grupo). */
    @Query(value = "SELECT p.* FROM produto p WHERE " + FILTRO_TEXTO + FILTRO_CATEGORIAS + ORDEM,
            countQuery = "SELECT count(*) FROM produto p WHERE " + FILTRO_TEXTO + FILTRO_CATEGORIAS,
            nativeQuery = true)
    Page<Produto> buscarNasCategorias(@Param("texto") String texto,
            @Param("categoriaIds") Collection<Long> categoriaIds, Pageable pagina);
}
