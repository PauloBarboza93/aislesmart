package br.com.aislesmart.carrinho;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Resposta de todas as rotas do carrinho (04, seção 5; C10): os itens, a soma das
 * quantidades (número do ícone do carrinho) e o total, calculado no back-end.
 */
public record CarrinhoDTO(
        List<ItemCarrinhoDTO> itens,
        int quantidadeTotalItens,
        BigDecimal total,
        OffsetDateTime atualizadoEm) {
}
