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

import br.com.aislesmart.compartilhado.TratadorDeErros;

/**
 * Testa o GET /api/categorias (04, seção 4.1) com as categorias do seed (V3):
 * 5 grupos e 16 subcategorias, tudo em ordem alfabética do português.
 */
@SpringBootTest
class CategoriaControllerTest {

    @Autowired
    private CatalogoService catalogoService;

    private MockMvc mockMvc;

    @BeforeEach
    void montarMockMvc() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CategoriaController(catalogoService))
                .setControllerAdvice(new TratadorDeErros())
                .build();
    }

    @Test
    void listaOsGruposEmOrdemAlfabetica() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome",
                        contains("Bebidas", "Hortifrúti", "Lanches", "Laticínios", "Mercearia")))
                .andExpect(jsonPath("$[*].subcategorias[*]", hasSize(16)));
    }

    @Test
    void subcategoriasComAcentoFicamNoLugarCerto() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(jsonPath("$[0].subcategorias[*].nome",
                        contains("Águas", "Chás prontos", "Refrigerantes", "Sucos")))
                .andExpect(jsonPath("$[4].subcategorias[*].nome",
                        contains("Açúcar e adoçantes", "Arroz e feijão", "Café", "Massas")));
    }
}
