package br.com.aislesmart.assistente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.aislesmart.compartilhado.TratadorDeErros;
import reactor.core.publisher.Flux;

/**
 * Testa o POST /api/chat (04, seção 7) com um modelo de mentira, que responde sempre o mesmo texto.
 * Assim o teste é rápido, dá sempre o mesmo resultado e não precisa do Ollama nem do banco.
 */
class ChatControllerTest {

    private static final String CONVERSA = "6f1c2a9e-3b4d-4c8e-9a51-2d7e8f0b1c34";

    /** Faz o papel do qwen3:8b: guarda o que recebeu e responde em três pedaços. */
    static class ModeloDeMentira implements ChatModel {

        private Prompt recebido;

        @Override
        public ChatResponse call(Prompt prompt) {
            throw new UnsupportedOperationException("o chat só usa stream");
        }

        @Override
        public Flux<ChatResponse> stream(Prompt prompt) {
            recebido = prompt;
            return Flux.just("Olá", "! Como posso", " ajudar?")
                    .map(texto -> new ChatResponse(List.of(new Generation(new AssistantMessage(texto)))));
        }
    }

    private final ModeloDeMentira modelo = new ModeloDeMentira();

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ChatController(new AssistenteService(ChatClient.builder(modelo))))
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
}
