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
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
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
                    // Sem repositório, esta memória fica só no Java: o teste não precisa do banco.
                    new AssistenteService(ChatClient.builder(modelo), MessageWindowChatMemory.builder().build(),
                            Duration.ofSeconds(2))))
            .setControllerAdvice(new TratadorDeErros())
            .build();

    private ResultActions enviar(String corpo) throws Exception {
        return mockMvc.perform(post("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .content(corpo));
    }

    private String corpo(String mensagem) {
        return corpo(CONVERSA, mensagem);
    }

    private String corpo(String conversaId, String mensagem) {
        return "{\"conversaId\": \"" + conversaId + "\", \"mensagem\": \"" + mensagem + "\"}";
    }

    // Envia "oi" e devolve tudo o que chegou, do primeiro ao último evento.
    private String conversar() throws Exception {
        return conversar(CONVERSA, "oi");
    }

    private String conversar(String conversaId, String mensagem) throws Exception {
        MvcResult resposta = enviar(corpo(conversaId, mensagem)).andExpect(request().asyncStarted()).andReturn();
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

    // ===== Memória da conversa (06, seção 5.2) =====

    @Test
    void modeloRecebeAsMensagensAnterioresDaConversa() throws Exception {
        conversar(CONVERSA, "Meu nome é Ana");
        conversar(CONVERSA, "Qual é o meu nome?");

        // A primeira mensagem é a instrução; depois, a conversa em ordem.
        assertThat(modelo.recebido.getInstructions()).extracting(Message::getText)
                .hasSize(4)
                .endsWith("Meu nome é Ana", "Olá! Como posso ajudar?", "Qual é o meu nome?");
    }

    @Test
    void umaConversaNaoVeAOutra() throws Exception {
        conversar(CONVERSA, "Meu nome é Ana");
        conversar("0b9d7c52-1f0e-4f7a-8a43-5c1d2e3f4a5b", "Qual é o meu nome?");

        // Só a instrução e a pergunta nova.
        assertThat(modelo.recebido.getInstructions()).hasSize(2);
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
