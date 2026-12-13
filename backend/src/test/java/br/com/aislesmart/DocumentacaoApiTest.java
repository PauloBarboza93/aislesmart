package br.com.aislesmart;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Confere que o springdoc-openapi gera a descrição da API (04, seção 8).
 * A página Swagger UI (/swagger-ui.html) é montada a partir deste JSON (/v3/api-docs).
 */
@SpringBootTest
class DocumentacaoApiTest {

    @Autowired
    private WebApplicationContext aplicacao;

    @Test
    void descricaoDaApiListaOsEndpointsDoCatalogo() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(aplicacao).build();

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/categorias']").exists())
                .andExpect(jsonPath("$.paths['/api/produtos']").exists())
                .andExpect(jsonPath("$.paths['/api/produtos/{id}']").exists())
                // A página aparece como "page" e "size" separados (@ParameterObject), e não como "pagina".
                .andExpect(jsonPath("$.paths['/api/produtos'].get.parameters[*].name",
                        hasItems("busca", "categoriaId", "page", "size")))
                .andExpect(jsonPath("$.paths['/api/produtos'].get.parameters[*].name",
                        not(hasItem("pagina"))));
    }
}
