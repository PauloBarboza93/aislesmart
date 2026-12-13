package br.com.aislesmart.catalogo;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Testa o GET /api/produtos (04, seção 4.2) com os 40 produtos do seed (V3):
 * páginas, filtro por categoria e busca sem acento (C17).
 *
 * Diferente dos outros testes, o MockMvc aqui usa a aplicação inteira
 * (webAppContextSetup), e não só um Controller. Assim o teste também confere a
 * configuração do application.yml (12 por página, no máximo 48).
 */
@SpringBootTest
class ListaDeProdutosTest {

    @Autowired
    private WebApplicationContext aplicacao;

    @Autowired
    private CategoriaRepository categoriaRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void montarMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(aplicacao).build();
    }

    // Os ids mudam se o banco for recriado, então o teste acha a categoria pelo nome.
    private Long idDaCategoria(String nome) {
        return categoriaRepository.findAll().stream()
                .filter(categoria -> categoria.getNome().equals(nome))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    @Test
    void semFiltroDevolve12PorPagina() throws Exception {
        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(12)))
                .andExpect(jsonPath("$.page.size").value(12))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(40))
                .andExpect(jsonPath("$.page.totalPages").value(4))
                // Na listagem não vai o número do estoque, só "disponivel" (C08).
                .andExpect(jsonPath("$.content[0].estoque").doesNotExist())
                .andExpect(jsonPath("$.content[0].disponivel").exists());
    }

    @Test
    void pedirMaisQue48Devolve48() throws Exception {
        mockMvc.perform(get("/api/produtos").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.size").value(48))
                .andExpect(jsonPath("$.content", hasSize(40)));
    }

    @Test
    void filtroPorGrupoIncluiTodasAsSubcategorias() throws Exception {
        // Mercearia: Café (5) + Arroz e feijão (4) + Massas (2) + Açúcar e adoçantes (2) = 13.
        String mercearia = idDaCategoria("Mercearia").toString();

        mockMvc.perform(get("/api/produtos").param("categoriaId", mercearia))
                .andExpect(jsonPath("$.page.totalElements").value(13))
                .andExpect(jsonPath("$.content", hasSize(12)));

        mockMvc.perform(get("/api/produtos").param("categoriaId", mercearia).param("page", "1"))
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void filtroPorSubcategoriaSempreEmOrdemDeNome() throws Exception {
        // O "sort" na URL é ignorado (C07): a ordem continua por nome.
        mockMvc.perform(get("/api/produtos")
                        .param("categoriaId", idDaCategoria("Café").toString())
                        .param("sort", "preco,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].nome", contains(
                        "Café em Cápsulas Torra Média",
                        "Café em Grãos Torra Escura",
                        "Café em Grãos Torra Média",
                        "Café Moído Especial Torra Clara",
                        "Café Moído Torra Média")))
                .andExpect(jsonPath("$.content[0].categoria.grupo").value("Mercearia"));
    }

    @Test
    void categoriaQueNaoExisteDa404() throws Exception {
        mockMvc.perform(get("/api/produtos").param("categoriaId", "999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("CATEGORIA_NAO_ENCONTRADA"));
    }

    @Test
    void categoriaQueNaoENumeroDa400() throws Exception {
        mockMvc.perform(get("/api/produtos").param("categoriaId", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"));
    }

    @Test
    void buscaSemAcentoEncontraNomeComAcento() throws Exception {
        // "cafe" encontra "Café" (C17), na mesma ordem por nome.
        mockMvc.perform(get("/api/produtos").param("busca", "cafe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(5))
                .andExpect(jsonPath("$.content[*].nome", contains(
                        "Café em Cápsulas Torra Média",
                        "Café em Grãos Torra Escura",
                        "Café em Grãos Torra Média",
                        "Café Moído Especial Torra Clara",
                        "Café Moído Torra Média")));
    }

    @Test
    void buscaIgnoraMaiusculasEspacosNasPontasEProcuraNaMarca() throws Exception {
        mockMvc.perform(get("/api/produtos").param("busca", "  CAFÉ  "))
                .andExpect(jsonPath("$.page.totalElements").value(5));

        // "Serra Alta" é marca, não está no nome dos produtos.
        mockMvc.perform(get("/api/produtos").param("busca", "serra alta"))
                .andExpect(jsonPath("$.page.totalElements").value(3));
    }

    @Test
    void buscaJuntoComCategoria() throws Exception {
        // "acucar" aparece em "Açúcar Cristal" (Mercearia) e em "Refrigerante de Cola Zero Açúcar" (Bebidas).
        mockMvc.perform(get("/api/produtos")
                        .param("busca", "acucar")
                        .param("categoriaId", idDaCategoria("Bebidas").toString()))
                .andExpect(jsonPath("$.content[*].nome", contains("Refrigerante de Cola Zero Açúcar")));
    }

    @Test
    void buscaSemResultadoNaoEErro() throws Exception {
        mockMvc.perform(get("/api/produtos").param("busca", "xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void buscaComMaisDe60CaracteresDa400() throws Exception {
        mockMvc.perform(get("/api/produtos").param("busca", "a".repeat(61)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"));
    }
}
