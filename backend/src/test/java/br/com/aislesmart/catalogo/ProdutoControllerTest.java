package br.com.aislesmart.catalogo;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.aislesmart.compartilhado.TratadorDeErros;

/**
 * Testa o GET /api/produtos/{id} (HU-02) com os dados do seed (V3).
 * Usa o CatalogoService de verdade (banco ligado) e o MockMvc para simular
 * as requisições, sem ligar o servidor. Só lê, não grava nada.
 */
@SpringBootTest
class ProdutoControllerTest {

    @Autowired
    private CatalogoService catalogoService;

    @Autowired
    private ProdutoRepository produtoRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void montarMockMvc() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProdutoController(catalogoService))
                .setControllerAdvice(new TratadorDeErros())
                .build();
    }

    // Os ids mudam se o banco for recriado, então o teste acha o produto pelo nome.
    private Long idPeloNome(String nome) {
        return produtoRepository.findAll().stream()
                .filter(produto -> produto.getNome().equals(nome))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    @Test
    void detalheTrazCategoriaComGrupoEAlergenicosSeparados() throws Exception {
        Long id = idPeloNome("Biscoito Cream Cracker");

        mockMvc.perform(get("/api/produtos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.marca").value("Crocante"))
                .andExpect(jsonPath("$.preco").value(5.49))
                .andExpect(jsonPath("$.categoria.nome").value("Biscoitos"))
                .andExpect(jsonPath("$.categoria.grupo").value("Lanches"))
                .andExpect(jsonPath("$.contemGluten").value(true))
                .andExpect(jsonPath("$.alergenicos.contem", contains("Cereais com glúten")))
                .andExpect(jsonPath("$.alergenicos.podeConter", contains("Leite", "Soja")))
                .andExpect(jsonPath("$.atributos", anEmptyMap()))
                .andExpect(jsonPath("$.disponivel").value(true));
    }

    @Test
    void produtoSemEstoqueApareceIndisponivel() throws Exception {
        Long id = idPeloNome("Feijão Preto");

        mockMvc.perform(get("/api/produtos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estoque").value(0))
                .andExpect(jsonPath("$.disponivel").value(false));
    }

    @Test
    void produtoQueNaoExisteDa404ComCodigo() throws Exception {
        mockMvc.perform(get("/api/produtos/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PRODUTO_NAO_ENCONTRADO"))
                .andExpect(jsonPath("$.detail").value("Produto 999999 não encontrado."));
    }
}
