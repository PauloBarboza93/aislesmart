package br.com.aislesmart.assistente;

/**
 * Dados do evento "erro": vem por último, no lugar do "fim", quando algo falha (04, seção 7.2).
 * O código é para o front-end; a mensagem aparece para o cliente.
 */
public record EventoErro(String codigo, String mensagem) {
}
