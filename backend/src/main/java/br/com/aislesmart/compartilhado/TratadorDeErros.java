package br.com.aislesmart.compartilhado;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Transforma os erros da API no formato Problem Details (RFC 9457), com o campo extra
 * "codigo" (04, seção 3.3). Vale para todos os Controllers do back-end.
 *
 * Estender ResponseEntityExceptionHandler faz os erros do próprio Spring
 * (rota que não existe, JSON mal formado...) também saírem nesse formato.
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    /** Erros previstos pelas regras da loja: 404 e 409. */
    @ExceptionHandler(ErroDeNegocioException.class)
    public ResponseEntity<ProblemDetail> tratarErroDeNegocio(ErroDeNegocioException erro) {
        ProblemDetail problema = criarProblema(erro.getCodigo(), erro.getMessage());
        return ResponseEntity.status(erro.getCodigo().getStatus()).body(problema);
    }

    /**
     * Valor no formato errado no caminho ou nos parâmetros
     * (ex.: /api/produtos/abc, quando o id precisa ser número): 400 VALIDACAO.
     */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException erro, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = criarProblema(CodigoErro.VALIDACAO, "Há campos inválidos na requisição.");
        String campo = erro.getPropertyName() != null ? erro.getPropertyName() : "parametro";
        problema.setProperty("erros", List.of(Map.of("campo", campo, "mensagem", "valor em formato inválido")));
        return ResponseEntity.status(CodigoErro.VALIDACAO.getStatus()).headers(headers).body(problema);
    }

    /**
     * Qualquer erro inesperado: 500 ERRO_INTERNO. O detalhe técnico vai só para o log
     * do back-end; o cliente recebe uma mensagem neutra (04, seção 3.2).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> tratarErroInesperado(Exception erro) {
        log.error("Erro inesperado", erro);
        ProblemDetail problema = criarProblema(CodigoErro.ERRO_INTERNO, "Algo deu errado. Tente de novo em instantes.");
        return ResponseEntity.status(CodigoErro.ERRO_INTERNO.getStatus()).body(problema);
    }

    private ProblemDetail criarProblema(CodigoErro codigo, String mensagem) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(codigo.getStatus(), mensagem);
        problema.setProperty("codigo", codigo.name());
        return problema;
    }
}
