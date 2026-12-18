package br.com.aislesmart.pedidos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca pedidos no banco. Sem "public" de propósito: só o pacote pedidos
 * usa este Repository (02, seção 3; AGENTS.md).
 */
interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Consulta montada pelo nome do método: ... WHERE usuario_id = ? ORDER BY criado_em DESC, id DESC.
    // O id desempata dois pedidos criados no mesmo instante (o mais novo tem o id maior).
    List<Pedido> findByUsuarioIdOrderByCriadoEmDescIdDesc(Long usuarioId);

    // ... WHERE id = ? AND usuario_id = ?: pedido de outro usuário não é achado, igual a um
    // pedido que não existe (C12).
    Optional<Pedido> findByIdAndUsuarioId(Long id, Long usuarioId);
}
