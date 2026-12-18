package br.com.aislesmart.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

import jakarta.persistence.EntityManager;

import br.com.aislesmart.compartilhado.UsuarioAtual;

/**
 * Testa o POST /api/pedidos (04, seção 6.1; HU-04) com a aplicação inteira e o banco de verdade.
 *
 * @Transactional: o pedido criado, a baixa do estoque e as mudanças de preço e estoque feitas
 * pelo teste são desfeitas no fim de cada teste. O banco do curl não muda.
 */
@SpringBootTest
@Transactional
class FecharPedidoTest {

    private static final String CAFE = "Café em Grãos Torra Média"; // R$ 38,90
    private static final String LEITE = "Leite Sem Lactose";        // R$ 6,49

    @Autowired
    private WebApplicationContext aplicacao;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UsuarioAtual usuarioAtual;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararCarrinhoVazio() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(aplicacao).build();
        Long anaId = usuarioAtual.id();
        // Começa sem carrinho, mesmo que exista um de testes manuais (desfeito no fim do teste).
        jdbc.update("DELETE FROM item_carrinho WHERE carrinho_id IN (SELECT id FROM carrinho WHERE usuario_id = ?)", anaId);
        jdbc.update("DELETE FROM carrinho WHERE usuario_id = ?", anaId);
    }

    // Os ids mudam se o banco for recriado, então o teste acha o produto pelo nome.
    private Long idDoProduto(String nome) {
        return jdbc.queryForObject("SELECT id FROM produto WHERE nome = ?", Long.class, nome);
    }

    /**
     * O teste e a aplicação usam a mesma transação. O JPA guarda mudanças na memória e só grava
     * no banco no "flush"; o JdbcTemplate lê e grava direto no banco. Antes de usar o JdbcTemplate,
     * o teste grava o que está na memória (flush) e esquece os objetos lidos (clear), para a
     * próxima requisição ler do banco o estoque e o preço mudados pelo teste.
     */
    private void sincronizarComOBanco() {
        entityManager.flush();
        entityManager.clear();
    }

    private int estoqueDe(String nome) {
        sincronizarComOBanco();
        return jdbc.queryForObject("SELECT estoque FROM produto WHERE nome = ?", Integer.class, nome);
    }

    private void definirEstoque(String nome, int estoque) {
        sincronizarComOBanco();
        jdbc.update("UPDATE produto SET estoque = ? WHERE nome = ?", estoque, nome);
    }

    private int quantidadeDePedidos() {
        sincronizarComOBanco();
        return jdbc.queryForObject("SELECT count(*) FROM pedido", Integer.class);
    }

    // Põe o produto no carrinho pelo endereço de verdade (POST /api/carrinho/itens).
    private void colocarNoCarrinho(String nome, int quantidade) throws Exception {
        mockMvc.perform(post("/api/carrinho/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"produtoId\": " + idDoProduto(nome) + ", \"quantidade\": " + quantidade + "}"))
                .andExpect(status().isOk());
    }

    @Test
    void carrinhoVazioDa409() throws Exception {
        int pedidosAntes = quantidadeDePedidos();

        mockMvc.perform(post("/api/pedidos"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CARRINHO_VAZIO"))
                .andExpect(jsonPath("$.detail").value("O carrinho está vazio."));

        assertThat(quantidadeDePedidos()).isEqualTo(pedidosAntes);
    }

    @Test
    void criaOPedidoBaixaOEstoqueEEsvaziaOCarrinho() throws Exception {
        int estoqueCafe = estoqueDe(CAFE);
        int estoqueLeite = estoqueDe(LEITE);
        colocarNoCarrinho(CAFE, 2);
        colocarNoCarrinho(LEITE, 3);

        MvcResult resposta = mockMvc.perform(post("/api/pedidos"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RECEBIDO"))
                .andExpect(jsonPath("$.total").value(97.27)) // 2 x 38,90 + 3 x 6,49
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.itens[0].nomeProduto").value(CAFE))
                .andExpect(jsonPath("$.itens[0].subtotal").value(77.80))
                .andExpect(jsonPath("$.itens[1].nomeProduto").value(LEITE))
                .andReturn();

        // O cabeçalho Location aponta para o pedido novo.
        Integer id = JsonPath.read(resposta.getResponse().getContentAsString(), "$.id");
        assertThat(resposta.getResponse().getHeader("Location")).isEqualTo("/api/pedidos/" + id);

        // Estoque baixado.
        assertThat(estoqueDe(CAFE)).isEqualTo(estoqueCafe - 2);
        assertThat(estoqueDe(LEITE)).isEqualTo(estoqueLeite - 3);

        // Carrinho vazio.
        mockMvc.perform(get("/api/carrinho"))
                .andExpect(jsonPath("$.itens", hasSize(0)))
                .andExpect(jsonPath("$.total").value(0.00));

        // O pedido novo é o primeiro da lista "Meus pedidos".
        mockMvc.perform(get("/api/pedidos"))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].status").value("RECEBIDO"))
                .andExpect(jsonPath("$[0].quantidadeItens").value(5));
    }

    @Test
    void estoqueInsuficienteNaoGravaNada() throws Exception {
        colocarNoCarrinho(CAFE, 3);
        definirEstoque(CAFE, 1); // o estoque caiu depois de o café entrar no carrinho
        int pedidosAntes = quantidadeDePedidos();

        mockMvc.perform(post("/api/pedidos"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("ESTOQUE_INSUFICIENTE"))
                .andExpect(jsonPath("$.detail").value("Alguns itens não têm estoque suficiente."))
                .andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.itens[0].produtoId").value(idDoProduto(CAFE)))
                .andExpect(jsonPath("$.itens[0].estoqueDisponivel").value(1));

        // Nada mudou: sem pedido novo, estoque igual, carrinho igual.
        assertThat(quantidadeDePedidos()).isEqualTo(pedidosAntes);
        assertThat(estoqueDe(CAFE)).isEqualTo(1);
        mockMvc.perform(get("/api/carrinho"))
                .andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.itens[0].quantidade").value(3));
    }

    @Test
    void listaTodosOsItensComProblemaInclusiveOZerado() throws Exception {
        colocarNoCarrinho(CAFE, 3);
        colocarNoCarrinho(LEITE, 2);
        definirEstoque(CAFE, 0);  // zerou: entra na lista com estoqueDisponivel 0
        definirEstoque(LEITE, 1);

        mockMvc.perform(post("/api/pedidos"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("ESTOQUE_INSUFICIENTE"))
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.itens[0].produtoId").value(idDoProduto(CAFE)))
                .andExpect(jsonPath("$.itens[0].estoqueDisponivel").value(0))
                .andExpect(jsonPath("$.itens[1].produtoId").value(idDoProduto(LEITE)))
                .andExpect(jsonPath("$.itens[1].estoqueDisponivel").value(1));
    }

    @Test
    void precoDoPedidoNaoMudaSeOProdutoMudar() throws Exception {
        colocarNoCarrinho(LEITE, 1);
        String json = mockMvc.perform(post("/api/pedidos"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(json, "$.id");

        // O produto muda de preço depois da compra...
        sincronizarComOBanco();
        jdbc.update("UPDATE produto SET preco = 9.99 WHERE nome = ?", LEITE);

        // ...e o pedido continua com o preço copiado (D09).
        mockMvc.perform(get("/api/pedidos/" + id))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(6.49))
                .andExpect(jsonPath("$.total").value(6.49));
    }
}
