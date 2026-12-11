package br.com.aislesmart.catalogo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Resposta do GET /api/produtos/{id}, no formato do 04 (seção 4.3; HU-02).
 * Um record é uma classe só de dados: o Java cria sozinho o construtor e os
 * métodos de leitura, e o Jackson transforma cada campo numa chave do JSON.
 */
public record ProdutoDetalheDTO(
        Long id,
        String nome,
        String marca,
        String descricao,
        BigDecimal preco,
        BigDecimal quantidadeEmbalagem,
        String unidade,
        String imagemUrl,
        CategoriaResumoDTO categoria,
        String ingredientes,
        boolean contemLactose,
        boolean contemGluten,
        AlergenicosDTO alergenicos,
        Map<String, Object> atributos,
        int estoque,
        boolean disponivel,
        LocalDate dataValidade) {

    static ProdutoDetalheDTO de(Produto produto) {
        return new ProdutoDetalheDTO(
                produto.getId(),
                produto.getNome(),
                produto.getMarca(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getQuantidadeEmbalagem(),
                produto.getUnidade(),
                produto.getImagemUrl(),
                CategoriaResumoDTO.de(produto.getCategoria()),
                produto.getIngredientes(),
                produto.isContemLactose(),
                produto.isContemGluten(),
                AlergenicosDTO.de(produto.getAlergenicos()),
                // Sem atributos no banco (NULL), a API devolve {} (04, seção 4.3).
                produto.getAtributos() != null ? produto.getAtributos() : Map.of(),
                produto.getEstoque(),
                produto.isDisponivel(),
                produto.getDataValidade());
    }
}
