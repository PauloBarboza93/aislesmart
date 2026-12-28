package br.com.aislesmart.carrinho;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import br.com.aislesmart.compartilhado.UsuarioAtual;

/**
 * Testa as rotas do carrinho (04, seção 5) com a aplicação inteira e o banco de verdade.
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
        // Estoque fixo do café: os pedidos feitos à mão na loja baixam o estoque de verdade.
        jdbc.update("UPDATE produto SET estoque = 30 WHERE nome = ?", "Café em Grãos Torra Média");
    }

    // Os ids mudam se o banco for recriado, então o teste acha o produto pelo nome.
    private Long idDoProduto(String nome) {
        return jdbc.queryForObject("SELECT id FROM produto WHERE nome = ?", Long.class, nome);
    }

    // POST /api/carrinho/itens com o corpo { "produtoId": ..., "quantidade": ... }.
    private ResultActions adicionar(Long produtoId, int quantidade) throws Exception {
        return mockMvc.perform(post("/api/carrinho/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"produtoId\": " + produtoId + ", \"quantidade\": " + quantidade + "}"));
    }

    // PUT /api/carrinho/itens/{produtoId} com o corpo { "quantidade": ... }.
    private ResultActions alterar(Long produtoId, int quantidade) throws Exception {
        return mockMvc.perform(put("/api/carrinho/itens/" + produtoId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantidade\": " + quantidade + "}"));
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

    // ===== POST /api/carrinho/itens (04, seção 5.2) =====

    @Test
    void adicionaProdutoNovoEDevolveOCarrinho() throws Exception {
        Long cafe = idDoProduto("Café em Grãos Torra Média");

        adicionar(cafe, 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.itens[0].produtoId").value(cafe))
                .andExpect(jsonPath("$.itens[0].quantidade").value(2))
                .andExpect(jsonPath("$.quantidadeTotalItens").value(2))
                .andExpect(content().string(containsString("\"total\":77.80")));
    }

    @Test
    void adicionarDeNovoSomaNaMesmaLinha() throws Exception {
        Long cafe = idDoProduto("Café em Grãos Torra Média");

        adicionar(cafe, 2).andExpect(status().isOk());
        adicionar(cafe, 1)
                .andExpect(status().isOk())
                // Uma linha só, com 2 + 1 (D08).
                .andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.itens[0].quantidade").value(3));
    }

    @Test
    void produtoQueNaoExisteDa404() throws Exception {
        adicionar(999999L, 1)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PRODUTO_NAO_ENCONTRADO"));
    }

    @Test
    void produtoSemEstoqueDa409Indisponivel() throws Exception {
        adicionar(idDoProduto("Feijão Preto"), 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("PRODUTO_INDISPONIVEL"))
                .andExpect(jsonPath("$.detail").value("Feijão Preto está indisponível no momento."));
    }

    @Test
    void somaQuePassaDoEstoqueDa409ENaoMudaNada() throws Exception {
        // O café começa com 30 em estoque (@BeforeEach): 25 cabem, 25 + 6 = 31 não.
        Long cafe = idDoProduto("Café em Grãos Torra Média");
        adicionar(cafe, 25).andExpect(status().isOk());

        adicionar(cafe, 6)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("ESTOQUE_INSUFICIENTE"))
                .andExpect(jsonPath("$.detail").value("Só há 30 unidades de Café em Grãos Torra Média em estoque."))
                // Dados extras para o front-end (04, seção 3.3).
                .andExpect(jsonPath("$.produtoId").value(cafe))
                .andExpect(jsonPath("$.estoqueDisponivel").value(30));

        // O carrinho continua com 25.
        mockMvc.perform(get("/api/carrinho"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(25));
    }

    @Test
    void quantidadeForaDoLimiteDa400ComListaDeErros() throws Exception {
        adicionar(idDoProduto("Café em Grãos Torra Média"), 0)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.erros[0].campo").value("quantidade"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("deve ser no mínimo 1"));
    }

    // ===== PUT /api/carrinho/itens/{produtoId} (04, seção 5.3) =====

    @Test
    void putDefineAQuantidadeExata() throws Exception {
        Long cafe = idDoProduto("Café em Grãos Torra Média");
        adicionar(cafe, 2).andExpect(status().isOk());

        alterar(cafe, 5)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(1)))
                // Troca (5), não soma (2 + 5).
                .andExpect(jsonPath("$.itens[0].quantidade").value(5))
                // 5 x 38,90 = 194,50
                .andExpect(content().string(containsString("\"total\":194.50")));
    }

    @Test
    void putEmProdutoForaDoCarrinhoDa404() throws Exception {
        alterar(idDoProduto("Café em Grãos Torra Média"), 1)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("ITEM_NAO_ENCONTRADO"));
    }

    @Test
    void putAcimaDoEstoqueDa409ENaoMudaNada() throws Exception {
        Long cafe = idDoProduto("Café em Grãos Torra Média");
        adicionar(cafe, 2).andExpect(status().isOk());

        // O café começa com 30 em estoque (@BeforeEach).
        alterar(cafe, 31)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("ESTOQUE_INSUFICIENTE"))
                .andExpect(jsonPath("$.estoqueDisponivel").value(30));

        mockMvc.perform(get("/api/carrinho"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(2));
    }

    @Test
    void putAcimaDe99Da400() throws Exception {
        Long cafe = idDoProduto("Café em Grãos Torra Média");
        adicionar(cafe, 1).andExpect(status().isOk());

        alterar(cafe, 100)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.erros[0].campo").value("quantidade"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("deve ser no máximo 99"));
    }

    // ===== DELETE /api/carrinho/itens/{produtoId} (04, seção 5.4) =====

    @Test
    void deleteRemoveOItemEDevolveONovoTotal() throws Exception {
        Long cafe = idDoProduto("Café em Grãos Torra Média");
        Long biscoito = idDoProduto("Biscoito Cream Cracker");
        adicionar(cafe, 2).andExpect(status().isOk());
        adicionar(biscoito, 3).andExpect(status().isOk());

        mockMvc.perform(delete("/api/carrinho/itens/" + cafe))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.itens[0].nome").value("Biscoito Cream Cracker"))
                .andExpect(jsonPath("$.quantidadeTotalItens").value(3))
                // Sobra só o biscoito: 3 x 5,49 = 16,47
                .andExpect(content().string(containsString("\"total\":16.47")));
    }

    @Test
    void deleteDeProdutoQueNaoEstaNoCarrinhoDa200() throws Exception {
        adicionar(idDoProduto("Biscoito Cream Cracker"), 1).andExpect(status().isOk());

        mockMvc.perform(delete("/api/carrinho/itens/" + idDoProduto("Café em Grãos Torra Média")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(1)));
    }

    @Test
    void deleteDeProdutoQueNaoExisteDa404() throws Exception {
        mockMvc.perform(delete("/api/carrinho/itens/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PRODUTO_NAO_ENCONTRADO"));
    }
}
