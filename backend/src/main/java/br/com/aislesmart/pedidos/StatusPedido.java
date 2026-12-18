package br.com.aislesmart.pedidos;

/**
 * Status do pedido (03, seção 4.4; 04, seção 6.3).
 * Os nomes são iguais aos valores gravados na coluna pedido.status.
 * A API envia o código; o front-end mostra o texto ("Em separação").
 */
public enum StatusPedido {
    RECEBIDO,
    EM_SEPARACAO,
    SAIU_PARA_ENTREGA,
    ENTREGUE,
    CANCELADO
}
