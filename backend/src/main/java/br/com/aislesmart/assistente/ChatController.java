package br.com.aislesmart.assistente;

import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;

/** Endpoint do chat (04, seção 7). Só recebe a mensagem e chama o AssistenteService. */
@RestController
public class ChatController {

    private final AssistenteService assistenteService;

    ChatController(AssistenteService assistenteService) {
        this.assistenteService = assistenteService;
    }

    /**
     * POST /api/chat: a resposta chega aos poucos, em SSE (Server-Sent Events, eventos
     * enviados pelo servidor). O "produces" diz ao Spring para usar esse formato.
     * Erro: 400 VALIDACAO, em JSON normal, antes de a resposta começar. Falhas depois disso
     * chegam como um evento "erro" (04, seção 7.2).
     */
    @PostMapping(path = "/api/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Object>> conversar(@Valid @RequestBody MensagemChatRequest pedido) {
        return assistenteService.responder(pedido.conversaId(), pedido.mensagem());
    }
}
