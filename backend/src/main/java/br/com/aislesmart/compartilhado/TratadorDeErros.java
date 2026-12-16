package br.com.aislesmart.compartilhado;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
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
        // Dados extras viram campos da resposta (ex.: "produtoId" e "estoqueDisponivel").
        erro.getDados().forEach(problema::setProperty);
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
     * Corpo JSON que não passou nas regras do @Valid (ex.: quantidade 0, campo faltando): 400 VALIDACAO.
     * A lista "erros" diz qual campo falhou e por quê (04, seção 3.3). As mensagens são as escritas
     * em português em cada regra (ex.: @Min(value = 1, message = "deve ser no mínimo 1")).
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException erro,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = criarProblema(CodigoErro.VALIDACAO, "Há campos inválidos na requisição.");
        // Ordem por nome do campo, para a resposta sair sempre igual.
        List<Map<String, String>> erros = erro.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(campo -> Map.of("campo", campo.getField(),
                        "mensagem", String.valueOf(campo.getDefaultMessage())))
                .toList();
        problema.setProperty("erros", erros);
        return ResponseEntity.status(CodigoErro.VALIDACAO.getStatus()).headers(headers).body(problema);
    }

    /**
     * Corpo que nem chega a ser lido: JSON mal formado, corpo vazio ou texto onde
     * deveria vir número (ex.: "quantidade": "dois"): 400 VALIDACAO.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException erro,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = criarProblema(CodigoErro.VALIDACAO, "O corpo da requisição não é um JSON válido.");
        problema.setProperty("erros", List.of(Map.of("campo", "corpo", "mensagem", "JSON mal formado ou campo com tipo errado")));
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
