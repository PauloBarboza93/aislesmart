package br.com.aislesmart.compartilhado;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Confere o formato dos erros (04, seção 3.3) com um Controller de mentira,
 * que só existe neste teste. Não precisa do banco: o MockMvc simula as
 * requisições sem ligar o servidor.
 */
class TratadorDeErrosTest {

    // Corpo de mentira, com as mesmas regras do item do carrinho (04, seção 5.2).
    record CorpoDeTeste(
            @NotNull(message = "é obrigatório") Long produtoId,
            @NotNull(message = "é obrigatório")
            @Min(value = 1, message = "deve ser no mínimo 1")
            @Max(value = 99, message = "deve ser no máximo 99") Integer quantidade) {
    }

    @RestController
    static class ControllerDeTeste {

        @PostMapping("/teste/corpo")
        void corpo(@Valid @RequestBody CorpoDeTeste corpo) {
        }

        @GetMapping("/teste/nao-encontrado")
        void naoEncontrado() {
            throw new ErroDeNegocioException(CodigoErro.PRODUTO_NAO_ENCONTRADO, "Produto não encontrado.");
        }

        @GetMapping("/teste/numero/{id}")
        void numero(@PathVariable Long id) {
        }

        @GetMapping("/teste/erro-inesperado")
        void erroInesperado() {
            throw new IllegalStateException("detalhe interno que o cliente não pode ver");
        }
    }

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ControllerDeTeste())
            .setControllerAdvice(new TratadorDeErros())
            .build();

    @Test
    void erroDeNegocioViraProblemDetailComCodigo() throws Exception {
        mockMvc.perform(get("/teste/nao-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Produto não encontrado."))
                .andExpect(jsonPath("$.instance").value("/teste/nao-encontrado"))
                .andExpect(jsonPath("$.codigo").value("PRODUTO_NAO_ENCONTRADO"));
    }

    @Test
    void valorQueNaoENumeroViraValidacao() throws Exception {
        mockMvc.perform(get("/teste/numero/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.erros[0].campo").value("id"));
    }

    @Test
    void erroInesperadoNaoMostraDetalheInterno() throws Exception {
        mockMvc.perform(get("/teste/erro-inesperado"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERRO_INTERNO"))
                .andExpect(content().string(not(containsString("detalhe interno"))));
    }

    @Test
    void campoForaDaRegraViraValidacaoComListaDeErros() throws Exception {
        mockMvc.perform(post("/teste/corpo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.detail").value("Há campos inválidos na requisição."))
                // Em ordem de nome: produtoId vem antes de quantidade.
                .andExpect(jsonPath("$.erros[0].campo").value("produtoId"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("é obrigatório"))
                .andExpect(jsonPath("$.erros[1].campo").value("quantidade"))
                .andExpect(jsonPath("$.erros[1].mensagem").value("deve ser no mínimo 1"));
    }

    @Test
    void jsonMalFormadoViraValidacao() throws Exception {
        mockMvc.perform(post("/teste/corpo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"produtoId\": 1, \"quantidade\": \"dois\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.erros[0].campo").value("corpo"));
    }
}
