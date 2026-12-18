package br.com.aislesmart.pedidos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Pedido simulado (03, seção 4.4). O id é o número do pedido (HU-04).
 * É criado pelo POST /api/pedidos com status RECEBIDO.
 * O status não tem setter: só mudaria por um método próprio (D11), que fica para o futuro.
 */
@Entity
@Table(name = "pedido")
class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Só o número do usuário, sem ligação JPA com a classe Usuario (03, seção 4.5).
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    // STRING grava o nome do valor ("RECEBIDO"), e não a posição dele na lista.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPedido status;

    // Dinheiro em BigDecimal, nunca em double, que arredonda centavos.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "status_atualizado_em", nullable = false)
    private OffsetDateTime statusAtualizadoEm;

    // Itens na ordem em que foram gravados.
    // cascade: salvar o pedido salva os itens junto.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<ItemPedido> itens = new ArrayList<>();

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected Pedido() {
    }

    /**
     * Pedido novo (04, seção 6.1): status RECEBIDO e total zero até os itens entrarem.
     * O banco não tem valor padrão para as datas, então o Java preenche as duas.
     */
    Pedido(Long usuarioId) {
        OffsetDateTime agora = OffsetDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        this.usuarioId = usuarioId;
        this.status = StatusPedido.RECEBIDO;
        this.total = new BigDecimal("0.00");
        this.criadoEm = agora;
        this.statusAtualizadoEm = agora;
    }

    /** Copia nome e preço do momento da compra (D09) e soma o subtotal no total. */
    void adicionarItem(Long produtoId, String nomeProduto, BigDecimal precoUnitario, int quantidade) {
        itens.add(new ItemPedido(this, produtoId, nomeProduto, precoUnitario, quantidade));
        total = total.add(precoUnitario.multiply(BigDecimal.valueOf(quantidade)));
    }

    Long getId() {
        return id;
    }

    Long getUsuarioId() {
        return usuarioId;
    }

    StatusPedido getStatus() {
        return status;
    }

    BigDecimal getTotal() {
        return total;
    }

    OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    OffsetDateTime getStatusAtualizadoEm() {
        return statusAtualizadoEm;
    }

    List<ItemPedido> getItens() {
        return itens;
    }
}
