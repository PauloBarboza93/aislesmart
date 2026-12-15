package br.com.aislesmart.carrinho;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import br.com.aislesmart.compartilhado.UsuarioAtual;

/**
 * Testa o GET /api/carrinho (04, seção 5.1) com a aplicação inteira e o banco de verdade.
 *
 * @Transactional: tudo o que o teste grava é desfeito no fim de cada teste. Assim o
 * carrinho que você usa no curl não é alterado pelos testes, e vice-versa.
 */
@SpringBootTest
@Transactional
class CarrinhoControllerTest {

    @Autowired
    private WebApplicationContext aplicacao;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UsuarioAtual usuarioAtual;

    private MockMvc mockMvc;
    private Long anaId;

    @BeforeEach
    void prepararCarrinhoVazio() {
        mockMvc = MockMvcBuilders.webAppContextSetup(aplicacao).build();
        anaId = usuarioAtual.id();
        // Começa sem carrinho, mesmo que exista um de testes manuais (desfeito no fim do teste).
        jdbc.update("DELETE FROM item_carrinho WHERE carrinho_id IN (SELECT id FROM carrinho WHERE usuario_id = ?)", anaId);
        jdbc.update("DELETE FROM carrinho WHERE usuario_id = ?", anaId);
    }

    // Os ids mudam se o banco for recriado, então o teste acha o produto pelo nome.
    private Long idDoProduto(String nome) {
        return jdbc.queryForObject("SELECT id FROM produto WHERE nome = ?", Long.class, nome);
    }

    private int carrinhosDaAna() {
        return jdbc.queryForObject("SELECT count(*) FROM carrinho WHERE usuario_id = ?", Integer.class, anaId);
    }

    @Test
    void semCarrinhoDevolveCarrinhoVazio() throws Exception {
        mockMvc.perform(get("/api/carrinho"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(0)))
                .andExpect(jsonPath("$.quantidadeTotalItens").value(0))
                .andExpect(jsonPath("$.atualizadoEm").exists())
                // Dinheiro sempre com duas casas (C05).
                .andExpect(content().string(containsString("\"total\":0.00")));
    }

    @Test
    void criaOCarrinhoSoNaPrimeiraConsulta() throws Exception {
        assertThat(carrinhosDaAna()).isZero();

        mockMvc.perform(get("/api/carrinho")).andExpect(status().isOk());
        mockMvc.perform(get("/api/carrinho")).andExpect(status().isOk());

        assertThat(carrinhosDaAna()).isEqualTo(1);
    }

    @Test
    void calculaSubtotaisETotalComOPrecoAtual() throws Exception {
        // Monta o carrinho direto no banco, porque o POST ainda não existe (passo 3).
        jdbc.update("INSERT INTO carrinho (usuario_id, atualizado_em) VALUES (?, now())", anaId);
        Long carrinhoId = jdbc.queryForObject("SELECT id FROM carrinho WHERE usuario_id = ?", Long.class, anaId);
        String item = "INSERT INTO item_carrinho (carrinho_id, produto_id, quantidade) VALUES (?, ?, ?)";
        jdbc.update(item, carrinhoId, idDoProduto("Café em Grãos Torra Média"), 2); // 2 x 38,90 = 77,80
        jdbc.update(item, carrinhoId, idDoProduto("Biscoito Cream Cracker"), 3);    // 3 x 5,49 = 16,47
        jdbc.update(item, carrinhoId, idDoProduto("Feijão Preto"), 1);              // 1 x 8,99, sem estoque

        mockMvc.perform(get("/api/carrinho"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(3)))
                // Na ordem em que entraram no carrinho.
                .andExpect(jsonPath("$.itens[0].nome").value("Café em Grãos Torra Média"))
                .andExpect(jsonPath("$.itens[0].marca").value("Grão Nobre"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(2))
                .andExpect(jsonPath("$.itens[0].estoqueDisponivel").value(30))
                .andExpect(jsonPath("$.itens[0].disponivel").value(true))
                .andExpect(content().string(containsString("\"subtotal\":77.80")))
                .andExpect(content().string(containsString("\"subtotal\":16.47")))
                // Produto que ficou sem estoque continua no carrinho, marcado como indisponível (04, seção 5).
                .andExpect(jsonPath("$.itens[2].nome").value("Feijão Preto"))
                .andExpect(jsonPath("$.itens[2].disponivel").value(false))
                .andExpect(jsonPath("$.quantidadeTotalItens").value(6))
                // 77,80 + 16,47 + 8,99 = 103,26
                .andExpect(content().string(containsString("\"total\":103.26")));
    }
}
