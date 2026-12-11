package br.com.aislesmart.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca produtos no banco. O Spring Data cria a implementação sozinho
 * (findById, findAll, count...).
 *
 * Sem "public" de propósito: só as classes do pacote catalogo enxergam este
 * Repository. Os outros módulos usam o CatalogoService (02, seção 3; AGENTS.md).
 */
interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
