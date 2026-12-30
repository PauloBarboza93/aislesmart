package br.com.aislesmart.assistente;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configura a memória das conversas do chat (06, seção 5.2; A08). */
@Configuration
class MemoriaConfig {

    /** 10 mensagens = as 5 últimas perguntas e respostas. Mais que isso deixa o modelo local lento. */
    private static final int MAXIMO_DE_MENSAGENS = 10;

    /** O ChatMemoryRepository é a peça do Spring AI que lê e grava na tabela SPRING_AI_CHAT_MEMORY. */
    @Bean
    ChatMemory memoriaDoChat(ChatMemoryRepository repositorio) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repositorio)
                .maxMessages(MAXIMO_DE_MENSAGENS)
                .build();
    }
}
