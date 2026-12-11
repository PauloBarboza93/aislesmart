package br.com.aislesmart.catalogo;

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
 * Categoria do catálogo, em dois níveis na mesma tabela (03, D01):
 * grupo grande (sem pai, ex.: "Mercearia") e subcategoria (com pai, ex.: "Café").
 * As categorias vêm do seed (V3); no MVP a loja só lê, por isso não há setters.
 */
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nome;

    // Vazio (null) quando a categoria é um grupo grande.
    // LAZY: o pai só é buscado no banco quando o código pede.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_pai_id")
    private Categoria categoriaPai;

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected Categoria() {
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Categoria getCategoriaPai() {
        return categoriaPai;
    }

    public boolean isGrupo() {
        return categoriaPai == null;
    }
}
