package br.com.aislesmart.compartilhado;

import org.springframework.http.HttpStatus;

/**
 * Lista de códigos de erro da API (04, seção 3.3), cada um com o status HTTP certo.
 * O front-end usa o "codigo" da resposta para decidir o que fazer.
 * Ter a lista num enum evita erro de digitação e status trocado.
 */
public enum CodigoErro {

    VALIDACAO(HttpStatus.BAD_REQUEST),
    CATEGORIA_NAO_ENCONTRADA(HttpStatus.NOT_FOUND),
    PRODUTO_NAO_ENCONTRADO(HttpStatus.NOT_FOUND),
    ITEM_NAO_ENCONTRADO(HttpStatus.NOT_FOUND),
    PEDIDO_NAO_ENCONTRADO(HttpStatus.NOT_FOUND),
    PRODUTO_INDISPONIVEL(HttpStatus.CONFLICT),
    ESTOQUE_INSUFICIENTE(HttpStatus.CONFLICT),
    CARRINHO_VAZIO(HttpStatus.CONFLICT),
    ERRO_INTERNO(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    CodigoErro(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
