package br.com.aislesmart.carrinho;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Carrinho de compras (03, seção 4.3). Um por usuário; é criado na primeira consulta (04, seção 5).
 * Não guarda preço: o total usa sempre o preço atual do produto (D08).
 */
@Entity
@Table(name = "carrinho")
class Carrinho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Só o número do usuário, sem ligação JPA com a classe Usuario (03, seção 4.5).
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    // Itens na ordem em que entraram no carrinho.
    // cascade + orphanRemoval: salvar o carrinho salva os itens, e tirar um item da lista apaga a linha no banco.
    @OneToMany(mappedBy = "carrinho", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ItemCarrinho> itens = new ArrayList<>();

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected Carrinho() {
    }

    Carrinho(Long usuarioId) {
        this.usuarioId = usuarioId;
        this.atualizadoEm = agora();
    }

    // Milissegundos bastam (04, seção 5: "2026-11-15T14:32:10.123-03:00").
    private static OffsetDateTime agora() {
        return OffsetDateTime.now().truncatedTo(ChronoUnit.MILLIS);
    }

    // Linha do produto no carrinho, se ele já estiver lá.
    private Optional<ItemCarrinho> itemDo(Long produtoId) {
        return itens.stream().filter(item -> item.getProdutoId().equals(produtoId)).findFirst();
    }

    /** Quantidade do produto que já está no carrinho (0 se não estiver). */
    int quantidadeDo(Long produtoId) {
        return itemDo(produtoId).map(ItemCarrinho::getQuantidade).orElse(0);
    }

    /**
     * Adiciona o produto. Se ele já está no carrinho, soma a quantidade (D08):
     * nunca há duas linhas do mesmo produto. O estoque é conferido antes, no Service.
     */
    void adicionar(Long produtoId, int quantidade) {
        itemDo(produtoId).ifPresentOrElse(
                item -> item.somar(quantidade),
                () -> itens.add(new ItemCarrinho(this, produtoId, quantidade)));
        atualizadoEm = agora();
    }

    /** O produto já está no carrinho? */
    boolean contem(Long produtoId) {
        return itemDo(produtoId).isPresent();
    }

    /** Troca a quantidade de um item que já está no carrinho (PUT). O estoque é conferido antes, no Service. */
    void definirQuantidade(Long produtoId, int quantidade) {
        itemDo(produtoId).orElseThrow().definirQuantidade(quantidade);
        atualizadoEm = agora();
    }

    /**
     * Tira o produto do carrinho (DELETE). Se ele não estava lá, não muda nada.
     * orphanRemoval faz o JPA apagar a linha do banco quando o item sai da lista.
     */
    void remover(Long produtoId) {
        if (itens.removeIf(item -> item.getProdutoId().equals(produtoId))) {
            atualizadoEm = agora();
        }
    }

    /** Tira todos os itens (o pedido foi fechado). orphanRemoval apaga as linhas do banco. */
    void esvaziar() {
        itens.clear();
        atualizadoEm = agora();
    }

    Long getId() {
        return id;
    }

    Long getUsuarioId() {
        return usuarioId;
    }

    OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    List<ItemCarrinho> getItens() {
        return itens;
    }
}
