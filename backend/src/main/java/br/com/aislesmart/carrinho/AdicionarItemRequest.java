package br.com.aislesmart.carrinho;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Corpo do POST /api/carrinho/itens: { "produtoId": 12, "quantidade": 1 } (04, seção 5.2).
 * As regras são conferidas pelo @Valid do Controller; as mensagens vão na lista "erros" do 400.
 * Integer (e não int) para o @NotNull funcionar: um int faltando viraria 0 sem avisar.
 */
public record AdicionarItemRequest(
        @NotNull(message = "é obrigatório")
        Long produtoId,

        @NotNull(message = "é obrigatório")
        @Min(value = 1, message = "deve ser no mínimo 1")
        @Max(value = 99, message = "deve ser no máximo 99")
        Integer quantidade) {
}
