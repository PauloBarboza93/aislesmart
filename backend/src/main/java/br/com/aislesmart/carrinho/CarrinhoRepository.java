package br.com.aislesmart.carrinho;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca carrinhos no banco. Sem "public" de propósito: só o pacote carrinho
 * usa este Repository (02, seção 3; AGENTS.md).
 */
interface CarrinhoRepository extends JpaRepository<Carrinho, Long> {

    // Consulta montada pelo nome do método: ... WHERE usuario_id = ?
    Optional<Carrinho> findByUsuarioId(Long usuarioId);
}
