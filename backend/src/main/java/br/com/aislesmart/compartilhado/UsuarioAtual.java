package br.com.aislesmart.compartilhado;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Diz quem é o usuário da requisição. No MVP é sempre a usuária de teste "Ana" (04, C03):
 * nenhuma rota recebe o id do usuário.
 *
 * Quando houver login, só esta classe muda (passa a ler o usuário do token);
 * o carrinho e os pedidos continuam chamando usuarioAtual.id() do mesmo jeito.
 */
@Service
public class UsuarioAtual {

    // E-mail da usuária criada pelo seed (V3). O e-mail é único no banco; o id pode mudar se o banco for recriado.
    static final String EMAIL_USUARIO_TESTE = "ana@exemplo.com";

    private final UsuarioRepository usuarioRepository;

    UsuarioAtual(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Id do usuário atual.
     * Se a Ana não existir, é erro de configuração (o seed não rodou): vira 500 ERRO_INTERNO,
     * com o detalhe só no log.
     */
    @Transactional(readOnly = true)
    public Long id() {
        return usuarioRepository.findByEmail(EMAIL_USUARIO_TESTE)
                .map(Usuario::getId)
                .orElseThrow(() -> new IllegalStateException(
                        "Usuária de teste " + EMAIL_USUARIO_TESTE + " não encontrada. O seed (V3) rodou?"));
    }
}
