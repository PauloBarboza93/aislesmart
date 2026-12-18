package br.com.aislesmart.pedidos;

import java.math.BigDecimal;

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
 * Uma linha do pedido (03, seção 4.4). Nome e preço são cópias do momento da compra (D09):
 * se o produto mudar depois, o pedido antigo continua igual.
 */
@Entity
@Table(name = "item_pedido")
class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    // Só o número do produto, sem ligação JPA com a classe Produto (03, seção 4.5).
    @Column(name = "produto_id", nullable = false)
    private Long produtoId;

    @Column(name = "nome_produto", nullable = false, length = 120)
    private String nomeProduto;

    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    @Column(nullable = false)
    private int quantidade;

    protected ItemPedido() {
    }

    ItemPedido(Pedido pedido, Long produtoId, String nomeProduto, BigDecimal precoUnitario, int quantidade) {
        this.pedido = pedido;
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
    }

    Long getProdutoId() {
        return produtoId;
    }

    String getNomeProduto() {
        return nomeProduto;
    }

    BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    int getQuantidade() {
        return quantidade;
    }
}
