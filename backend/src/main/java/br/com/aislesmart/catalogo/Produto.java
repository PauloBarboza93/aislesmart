package br.com.aislesmart.catalogo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Produto da loja (03, seção 4). Os produtos vêm do seed (V3).
 * A API nunca devolve esta classe direto: devolve DTOs (04, C04).
 */
@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 60)
    private String marca;

    @Column(nullable = false, columnDefinition = "text")
    private String descricao;

    // Sempre uma subcategoria (regra do seed e do CatalogoService).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Dinheiro em BigDecimal, nunca em double, que arredonda centavos.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "quantidade_embalagem", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidadeEmbalagem;

    // g, kg, ml, L ou un (a lista é conferida pelo banco).
    @Column(nullable = false, length = 3)
    private String unidade;

    @Column(nullable = false, columnDefinition = "text")
    private String ingredientes;

    @Column(name = "contem_lactose", nullable = false)
    private boolean contemLactose;

    @Column(name = "contem_gluten", nullable = false)
    private boolean contemGluten;

    // Zero = "Indisponível" (HU-02).
    @Column(nullable = false)
    private int estoque;

    @Column(name = "imagem_url", length = 255)
    private String imagemUrl;

    // Coluna JSONB: detalhes que variam por produto, ex.: {"torra": "média"} (03, D06).
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> atributos;

    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    // Alergênicos do produto (tabela produto_alergenico). "mappedBy" diz que quem
    // guarda a ligação é o campo "produto" de ProdutoAlergenico. Lista lida só quando o código pede.
    @OneToMany(mappedBy = "produto")
    private List<ProdutoAlergenico> alergenicos = new ArrayList<>();

    // Construtor vazio exigido pelo JPA (Java Persistence API).
    protected Produto() {
    }

    public boolean isDisponivel() {
        return estoque > 0;
    }

    /**
     * Tira do estoque a quantidade vendida (HU-04). Sem "public": só o CatalogoService chama.
     * O pedido confere o estoque antes; se mesmo assim faltar, é erro de programação (500),
     * e a exceção desfaz a transação inteira.
     */
    void baixarEstoque(int quantidade) {
        if (quantidade > estoque) {
            throw new IllegalStateException(
                    "Estoque do produto " + id + " insuficiente: " + estoque + " para baixar " + quantidade + ".");
        }
        estoque -= quantidade;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getMarca() {
        return marca;
    }

    public String getDescricao() {
        return descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public BigDecimal getQuantidadeEmbalagem() {
        return quantidadeEmbalagem;
    }

    public String getUnidade() {
        return unidade;
    }

    public String getIngredientes() {
        return ingredientes;
    }

    public boolean isContemLactose() {
        return contemLactose;
    }

    public boolean isContemGluten() {
        return contemGluten;
    }

    public int getEstoque() {
        return estoque;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public Map<String, Object> getAtributos() {
        return atributos;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public List<ProdutoAlergenico> getAlergenicos() {
        return alergenicos;
    }
}
