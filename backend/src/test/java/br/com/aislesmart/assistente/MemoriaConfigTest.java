package br.com.aislesmart.assistente;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Testa a memória do chat com o banco de verdade (03, seção 6.2). Não usa o modelo.
 *
 * Não usa @Transactional, porque o Spring AI grava com a transação dele. Por isso cada teste
 * usa uma conversa nova e a apaga no fim.
 */
@SpringBootTest
class MemoriaConfigTest {

    private final String conversaId = UUID.randomUUID().toString();

    @Autowired
    private ChatMemory memoria;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void apagarConversa() {
        memoria.clear(conversaId);
    }

    @Test
    void guardaNoBancoSoAsUltimas10Mensagens() {
        for (int i = 1; i <= 6; i++) { // 6 perguntas + 6 respostas = 12 mensagens
            memoria.add(conversaId, List.of(new UserMessage("pergunta " + i), new AssistantMessage("resposta " + i)));
        }

        // A primeira pergunta e a primeira resposta saíram.
        assertThat(memoria.get(conversaId)).extracting(Message::getText)
                .hasSize(10)
                .startsWith("pergunta 2", "resposta 2")
                .endsWith("pergunta 6", "resposta 6");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM spring_ai_chat_memory WHERE conversation_id = ?",
                Integer.class, conversaId)).isEqualTo(10);
    }
}
