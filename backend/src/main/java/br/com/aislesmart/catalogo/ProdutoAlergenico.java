package br.com.aislesmart.catalogo;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Liga um produto a um alergênico e diz se ele "contém" ou "pode conter" (03, D04).
 * A chave da tabela é a dupla (produto_id, alergenico_id): um produto não tem
 * o mesmo alergênico duas vezes.
 */
@Entity
@Table(name = "produto_alergenico")
@IdClass(ProdutoAlergenico.Chave.class)
public class ProdutoAlergenico {

    /**
     * A chave formada por duas colunas. Os nomes (produto, alergenico) precisam
     * ser iguais aos dos campos marcados com @Id logo abaixo.
     */
    public record Chave(Long produto, Long alergenico) implements Serializable {
    }

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id")
    private Produto produto;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alergenico_id")
    private Alergenico alergenico;

    // STRING grava o nome do valor ("CONTEM"), e não a posição dele na lista.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TipoAlergenico tipo;

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected ProdutoAlergenico() {
    }

    public Produto getProduto() {
        return produto;
    }

    public Alergenico getAlergenico() {
        return alergenico;
    }

    public TipoAlergenico getTipo() {
        return tipo;
    }
}
