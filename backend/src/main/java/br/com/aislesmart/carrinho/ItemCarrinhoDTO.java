package br.com.aislesmart.carrinho;

import java.math.BigDecimal;

import br.com.aislesmart.catalogo.ProdutoDetalheDTO;

/**
 * Um item na resposta do carrinho (04, seção 5).
 * precoUnitario é sempre o preço atual do produto (D08); subtotal = preço x quantidade.
 */
public record ItemCarrinhoDTO(
        Long produtoId,
        String nome,
        String marca,
        String imagemUrl,
        BigDecimal quantidadeEmbalagem,
        String unidade,
        BigDecimal precoUnitario,
        int quantidade,
        BigDecimal subtotal,
        int estoqueDisponivel,
        boolean disponivel) {

    static ItemCarrinhoDTO de(ItemCarrinho item, ProdutoDetalheDTO produto) {
        BigDecimal subtotal = produto.preco().multiply(BigDecimal.valueOf(item.getQuantidade()));
        return new ItemCarrinhoDTO(
                item.getProdutoId(),
                produto.nome(),
                produto.marca(),
                produto.imagemUrl(),
                produto.quantidadeEmbalagem(),
                produto.unidade(),
                produto.preco(),
                item.getQuantidade(),
                subtotal,
                produto.estoque(),
                produto.disponivel());
    }
}
