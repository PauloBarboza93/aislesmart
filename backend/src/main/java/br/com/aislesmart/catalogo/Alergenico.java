package br.com.aislesmart.catalogo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Um dos 8 grupos de alergênicos (ex.: "Leite", "Soja"), criados pelo seed (03, D03).
 */
@Entity
@Table(name = "alergenico")
public class Alergenico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String nome;

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected Alergenico() {
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}
