package br.com.aislesmart.catalogo;

import java.math.BigDecimal;

/**
 * Produto como aparece na listagem, no card (04, seção 4.2; HU-01).
 * Tem menos campos que o detalhe: no lugar do número do estoque, só "disponivel" (04, C08).
 */
public record ProdutoResumoDTO(
        Long id,
        String nome,
        String marca,
        BigDecimal preco,
        BigDecimal quantidadeEmbalagem,
        String unidade,
        String imagemUrl,
        CategoriaResumoDTO categoria,
        boolean disponivel) {

    static ProdutoResumoDTO de(Produto produto) {
        return new ProdutoResumoDTO(
                produto.getId(),
                produto.getNome(),
                produto.getMarca(),
                produto.getPreco(),
                produto.getQuantidadeEmbalagem(),
                produto.getUnidade(),
                produto.getImagemUrl(),
                CategoriaResumoDTO.de(produto.getCategoria()),
                produto.isDisponivel());
    }
}
