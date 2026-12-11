package br.com.aislesmart.compartilhado;

/**
 * Erro previsto pelas regras da loja (ex.: produto que não existe, falta de estoque).
 * Os Services lançam este erro; o TratadorDeErros transforma em resposta no formato do 04.
 *
 * Exemplo: throw new ErroDeNegocioException(CodigoErro.PRODUTO_NAO_ENCONTRADO, "Produto não encontrado.");
 */
public class ErroDeNegocioException extends RuntimeException {

    private final CodigoErro codigo;

    /**
     * @param codigo   código da lista do 04 (já traz o status HTTP)
     * @param mensagem texto em português que pode aparecer para o cliente
     */
    public ErroDeNegocioException(CodigoErro codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }

    public CodigoErro getCodigo() {
        return codigo;
    }
}
