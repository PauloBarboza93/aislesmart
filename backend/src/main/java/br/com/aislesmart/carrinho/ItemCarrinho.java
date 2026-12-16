package br.com.aislesmart.carrinho;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Uma linha do carrinho: um produto e a quantidade (03, seção 4.3).
 * Há no máximo uma linha por produto (D08): adicionar de novo soma a quantidade.
 */
@Entity
@Table(name = "item_carrinho")
class ItemCarrinho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrinho_id", nullable = false)
    private Carrinho carrinho;

    // Só o número do produto, sem ligação JPA com a classe Produto: nome, preço e estoque
    // vêm do CatalogoService (03, seção 4.5).
    @Column(name = "produto_id", nullable = false)
    private Long produtoId;

    @Column(nullable = false)
    private int quantidade;

    protected ItemCarrinho() {
    }

    ItemCarrinho(Carrinho carrinho, Long produtoId, int quantidade) {
        this.carrinho = carrinho;
        this.produtoId = produtoId;
        this.quantidade = quantidade;
    }

    void somar(int quantidade) {
        this.quantidade += quantidade;
    }

    void definirQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    Long getProdutoId() {
        return produtoId;
    }

    int getQuantidade() {
        return quantidade;
    }
}
