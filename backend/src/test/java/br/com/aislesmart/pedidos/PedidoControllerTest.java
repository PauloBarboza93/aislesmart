package br.com.aislesmart.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

/**
 * Testa as rotas de leitura dos pedidos (04, seções 6.2 e 6.3) com a aplicação inteira
 * e o banco de verdade. Usa os 4 pedidos do seed (V3).
 *
 * @Transactional: o que o teste grava (o "outro usuário") é desfeito no fim de cada teste.
 */
@SpringBootTest
@Transactional
class PedidoControllerTest {

    @Autowired
    private WebApplicationContext aplicacao;

    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(aplicacao).build();
    }

    // Os ids mudam se o banco for recriado, então o teste acha o pedido do seed pelo status.
    private Long idDoPedidoDoSeed(String status) {
        return jdbc.queryForObject("SELECT id FROM pedido WHERE status = ? ORDER BY id LIMIT 1", Long.class, status);
    }

    @Test
    void listaDoMaisNovoParaOMaisAntigo() throws Exception {
        String json = mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Pedidos feitos depois (RECEBIDO, no curl) aparecem antes; os do seed ficam no fim, nesta ordem.
        List<String> statusDaLista = JsonPath.read(json, "$[*].status");
        assertThat(statusDaLista).endsWith("EM_SEPARACAO", "SAIU_PARA_ENTREGA", "CANCELADO", "ENTREGUE");
    }

    @Test
    void resumoTrazTotalEQuantidadeDeItens() throws Exception {
        // EM_SEPARACAO: 1 café + 2 leites = 3 unidades, total 51.88.
        String json = mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        List<Integer> quantidades = JsonPath.read(json, "$[?(@.status == 'EM_SEPARACAO')].quantidadeItens");
        List<Double> totais = JsonPath.read(json, "$[?(@.status == 'EM_SEPARACAO')].total");
        assertThat(quantidades).containsExactly(3);
        assertThat(totais).containsExactly(51.88);
    }

    @Test
    void detalheTrazOsItensCopiados() throws Exception {
        Long id = idDoPedidoDoSeed("EM_SEPARACAO");

        mockMvc.perform(get("/api/pedidos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("EM_SEPARACAO"))
                .andExpect(jsonPath("$.total").value(51.88))
                .andExpect(jsonPath("$.criadoEm").exists())
                .andExpect(jsonPath("$.statusAtualizadoEm").exists())
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.itens[?(@.nomeProduto == 'Leite Sem Lactose')].quantidade").value(2))
                .andExpect(jsonPath("$.itens[?(@.nomeProduto == 'Leite Sem Lactose')].precoUnitario").value(6.49))
                .andExpect(jsonPath("$.itens[?(@.nomeProduto == 'Leite Sem Lactose')].subtotal").value(12.98));
    }

    @Test
    void pedidoQueNaoExisteDa404() throws Exception {
        mockMvc.perform(get("/api/pedidos/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PEDIDO_NAO_ENCONTRADO"))
                .andExpect(jsonPath("$.detail").value("Pedido 999999 não encontrado."));
    }

    @Test
    void pedidoDeOutroUsuarioDa404IgualAoQueNaoExiste() throws Exception {
        // Cria outro usuário com um pedido (desfeito no fim do teste).
        jdbc.update("INSERT INTO usuario (nome, email) VALUES ('Beto', 'beto@exemplo.com')");
        Long betoId = jdbc.queryForObject("SELECT id FROM usuario WHERE email = 'beto@exemplo.com'", Long.class);
        jdbc.update("INSERT INTO pedido (usuario_id, status, total, criado_em, status_atualizado_em) "
                + "VALUES (?, 'ENTREGUE', 10.00, now(), now())", betoId);
        Long pedidoDoBeto = jdbc.queryForObject("SELECT id FROM pedido WHERE usuario_id = ?", Long.class, betoId);

        // Não aparece na lista da Ana...
        String json = mockMvc.perform(get("/api/pedidos"))
                .andReturn().getResponse().getContentAsString();
        List<Integer> ids = JsonPath.read(json, "$[*].id");
        assertThat(ids).doesNotContain(pedidoDoBeto.intValue());

        // ...e o detalhe responde 404, como se o pedido não existisse (C12).
        mockMvc.perform(get("/api/pedidos/" + pedidoDoBeto))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PEDIDO_NAO_ENCONTRADO"));
    }

    @Test
    void idQueNaoEhNumeroDa400() throws Exception {
        mockMvc.perform(get("/api/pedidos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"));
    }
}
