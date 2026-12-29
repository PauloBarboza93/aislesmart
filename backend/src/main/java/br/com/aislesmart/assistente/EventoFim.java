package br.com.aislesmart.assistente;

/**
 * Dados do evento "fim", sempre o último quando dá tudo certo (04, seção 7.2).
 * A intenção (PRODUTOS, POLITICAS...) fica null até existir o roteador, na fase 8.
 */
public record EventoFim(String intencao) {
}
