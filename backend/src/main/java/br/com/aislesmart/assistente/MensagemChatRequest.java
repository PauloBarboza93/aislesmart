package br.com.aislesmart.assistente;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST /api/chat: { "conversaId": "6f1c2a9e-...", "mensagem": "Quero um café" } (04, seção 7.1).
 * O conversaId é um UUID (identificador único) criado pelo front-end. Por enquanto ele só é conferido;
 * passa a ser usado quando o chat ganhar memória.
 */
public record MensagemChatRequest(
        @NotNull(message = "é obrigatório")
        UUID conversaId,

        @NotBlank(message = "é obrigatória")
        @Size(max = 1000, message = "deve ter no máximo 1000 caracteres")
        String mensagem) {

    /** Tira os espaços das pontas antes de conferir as regras: eles não contam no limite. */
    public MensagemChatRequest {
        mensagem = mensagem == null ? null : mensagem.strip();
    }
}
