package br.com.aislesmart.carrinho;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Corpo do PUT /api/carrinho/itens/{produtoId}: { "quantidade": 3 } (04, seção 5.3).
 * Para tirar o item, usa-se o DELETE, por isso o mínimo é 1.
 */
public record AlterarQuantidadeRequest(
        @NotNull(message = "é obrigatório")
        @Min(value = 1, message = "deve ser no mínimo 1")
        @Max(value = 99, message = "deve ser no máximo 99")
        Integer quantidade) {
}
