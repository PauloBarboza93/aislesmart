package br.com.aislesmart.assistente;

/** Dados do evento "texto": um pedaço da resposta, ex.: { "conteudo": "Olá" } (04, seção 7.2). */
public record EventoTexto(String conteudo) {
}
