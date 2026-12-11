package br.com.aislesmart.catalogo;

import java.util.Comparator;
import java.util.List;

/**
 * Alergênicos do produto separados em "contém" e "pode conter" (03, D04; 04, seção 4.3).
 * Exemplo: { "contem": ["Cereais com glúten"], "podeConter": ["Leite", "Soja"] }.
 */
public record AlergenicosDTO(List<String> contem, List<String> podeConter) {

    static AlergenicosDTO de(List<ProdutoAlergenico> itens) {
        return new AlergenicosDTO(nomesDoTipo(itens, TipoAlergenico.CONTEM),
                nomesDoTipo(itens, TipoAlergenico.PODE_CONTER));
    }

    // Em ordem alfabética, para a resposta sair sempre igual.
    private static List<String> nomesDoTipo(List<ProdutoAlergenico> itens, TipoAlergenico tipo) {
        return itens.stream()
                .filter(item -> item.getTipo() == tipo)
                .map(item -> item.getAlergenico().getNome())
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
