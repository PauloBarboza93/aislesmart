package br.com.aislesmart.pedidos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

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
 * Por enquanto a classe só lê; criar pedido entra com o POST /api/pedidos.
 * O status não tem setter: só muda por um método próprio (D11).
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
    @OneToMany(mappedBy = "pedido")
    @OrderBy("id")
    private List<ItemPedido> itens = new ArrayList<>();

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected Pedido() {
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
