package br.com.aislesmart.compartilhado;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuário da loja (03, seção 4.2). No MVP só existe a usuária de teste "Ana", criada pelo seed (V3).
 * Só leitura: não há cadastro nem login no MVP.
 */
@Entity
@Table(name = "usuario")
class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 150, unique = true)
    private String email;

    // Quem preenche é o banco (DEFAULT now()), por isso o Java nunca grava este campo.
    @Column(name = "criado_em", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime criadoEm;

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected Usuario() {
    }

    Long getId() {
        return id;
    }

    String getNome() {
        return nome;
    }

    String getEmail() {
        return email;
    }
}
