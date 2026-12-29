package br.com.aislesmart.assistente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.ConnectException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import br.com.aislesmart.compartilhado.TratadorDeErros;
import reactor.core.publisher.Flux;

/**
 * Testa o POST /api/chat (04, seção 7) com um modelo de mentira, que responde sempre o mesmo texto.
 * Assim o teste é rápido, dá sempre o mesmo resultado e não precisa do Ollama nem do banco.
 */
class ChatControllerTest {

    private static final String CONVERSA = "6f1c2a9e-3b4d-4c8e-9a51-2d7e8f0b1c34";

    /** Faz o papel do qwen3:8b: guarda o que recebeu e responde em três pedaços, se o teste não mudar a resposta. */
    static class ModeloDeMentira implements ChatModel {

        private Prompt recebido;
        private Flux<String> resposta = Flux.just("Olá", "! Como posso", " ajudar?");

        @Override
        public ChatResponse call(Prompt prompt) {
            throw new UnsupportedOperationException("o chat só usa stream");
        }

        @Override
        public Flux<ChatResponse> stream(Prompt prompt) {
            recebido = prompt;
            return resposta.map(texto -> new ChatResponse(List.of(new Generation(new AssistantMessage(texto)))));
        }
    }

    private final ModeloDeMentira modelo = new ModeloDeMentira();

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ChatController(
                    new AssistenteService(ChatClient.builder(modelo), Duration.ofSeconds(2))))
            .setControllerAdvice(new TratadorDeErros())
            .build();

    private ResultActions enviar(String corpo) throws Exception {
        return mockMvc.perform(post("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .content(corpo));
    }

    private String corpo(String mensagem) {
        return "{\"conversaId\": \"" + CONVERSA + "\", \"mensagem\": \"" + mensagem + "\"}";
    }

    // Envia "oi" e devolve tudo o que chegou, do primeiro ao último evento.
    private String conversar() throws Exception {
        MvcResult resposta = enviar(corpo("oi")).andExpect(request().asyncStarted()).andReturn();
        mockMvc.perform(asyncDispatch(resposta)).andExpect(status().isOk());
        return resposta.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void respondeAosPoucosETerminaComFim() throws Exception {
        MvcResult resposta = enviar(corpo("  oi  "))
                .andExpect(status().isOk())
                .andExpect(request().asyncStarted())
                .andReturn();
        // A resposta é escrita em outra linha de execução; o asyncDispatch espera ela terminar.
        mockMvc.perform(asyncDispatch(resposta)).andExpect(status().isOk());

        assertThat(resposta.getResponse().getContentType()).startsWith("text/event-stream");
        assertThat(resposta.getResponse().getContentAsString(StandardCharsets.UTF_8)).isEqualTo("""
                event:texto
                data:{"conteudo":"Olá"}

                event:texto
                data:{"conteudo":"! Como posso"}

                event:texto
                data:{"conteudo":" ajudar?"}

                event:fim
                data:{"intencao":null}

                """);

        // O modelo recebeu a instrução da loja e a mensagem sem os espaços das pontas.
        assertThat(modelo.recebido.getSystemMessage().getText()).contains("AisleSmart");
        assertThat(modelo.recebido.getUserMessage().getText()).isEqualTo("oi");
    }

    @Test
    void mensagemSoComEspacosDa400() throws Exception {
        enviar(corpo("   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.erros[0].campo").value("mensagem"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("é obrigatória"));

        assertThat(modelo.recebido).isNull(); // nem chegou ao modelo
    }

    @Test
    void mensagemComMaisDe1000CaracteresDa400() throws Exception {
        enviar(corpo("a".repeat(1001)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("deve ter no máximo 1000 caracteres"));
    }

    @Test
    void semConversaIdDa400() throws Exception {
        enviar("{\"mensagem\": \"oi\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.erros[0].campo").value("conversaId"));
    }

    // ===== Falhas durante a resposta (06, seção 6) =====

    @Test
    void ollamaDesligadoViraAssistenteIndisponivel() throws Exception {
        modelo.resposta = Flux.error(new WebClientRequestException(new ConnectException("Connection refused"),
                HttpMethod.POST, URI.create("http://localhost:11434/api/chat"), new HttpHeaders()));

        assertThat(conversar()).isEqualTo("""
                event:erro
                data:{"codigo":"ASSISTENTE_INDISPONIVEL","mensagem":"O assistente está fora do ar. Tente de novo em instantes."}

                """);
    }

    @Test
    void respostaQueNaoTerminaViraTempoEsgotado() throws Exception {
        // Escreve um pedaço e trava; o tempo limite deste teste é de 2 segundos.
        modelo.resposta = Flux.just("Olá").concatWith(Flux.never());

        assertThat(conversar())
                .contains("{\"conteudo\":\"Olá\"}") // o que já chegou não se perde
                .contains("\"codigo\":\"TEMPO_ESGOTADO\"")
                .doesNotContain("event:fim");
    }

    @Test
    void falhaInesperadaNaoMostraDetalheInterno() throws Exception {
        modelo.resposta = Flux.error(new IllegalStateException("detalhe interno que o cliente não pode ver"));

        assertThat(conversar())
                .contains("\"codigo\":\"ERRO_INTERNO\"")
                .doesNotContain("detalhe interno")
                .doesNotContain("event:fim");
    }
}
