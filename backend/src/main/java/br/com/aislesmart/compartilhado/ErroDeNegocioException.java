package br.com.aislesmart.compartilhado;

import java.util.Map;

/**
 * Erro previsto pelas regras da loja (ex.: produto que não existe, falta de estoque).
 * Os Services lançam este erro; o TratadorDeErros transforma em resposta no formato do 04.
 *
 * Exemplo: throw new ErroDeNegocioException(CodigoErro.PRODUTO_NAO_ENCONTRADO, "Produto não encontrado.");
 *
 * Alguns erros levam dados extras para o front-end, que viram campos na resposta
 * (ex.: produtoId e estoqueDisponivel no ESTOQUE_INSUFICIENTE; 04, seção 3.3).
 */
public class ErroDeNegocioException extends RuntimeException {

    private final CodigoErro codigo;
    private final Map<String, Object> dados;

    /**
     * @param codigo   código da lista do 04 (já traz o status HTTP)
     * @param mensagem texto em português que pode aparecer para o cliente
     */
    public ErroDeNegocioException(CodigoErro codigo, String mensagem) {
        this(codigo, mensagem, Map.of());
    }

    /**
     * @param dados campos extras da resposta de erro (ex.: Map.of("produtoId", 12, "estoqueDisponivel", 3))
     */
    public ErroDeNegocioException(CodigoErro codigo, String mensagem, Map<String, Object> dados) {
        super(mensagem);
        this.codigo = codigo;
        this.dados = dados;
    }

    public CodigoErro getCodigo() {
        return codigo;
    }

    public Map<String, Object> getDados() {
        return dados;
    }
}
