package br.com.aislesmart.catalogo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lê produtos do seed (V3) para conferir que as entidades do catálogo
 * leem certo o JSONB, a categoria com o grupo e os alergênicos.
 * Precisa do banco ligado (docker compose up -d). Só lê, não grava nada.
 */
@SpringBootTest
@Transactional
class ProdutoRepositoryTest {

    @Autowired
    private ProdutoRepository produtoRepository;

    private Produto buscarPeloNome(String nome) {
        return produtoRepository.findAll().stream()
                .filter(produto -> produto.getNome().equals(nome))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void leCategoriaEAtributosJsonb() {
        Produto cafe = buscarPeloNome("Café em Grãos Torra Média");

        assertThat(cafe.getCategoria().getNome()).isEqualTo("Café");
        assertThat(cafe.getCategoria().getCategoriaPai().getNome()).isEqualTo("Mercearia");
        assertThat(cafe.getAtributos()).containsEntry("torra", "média");
        assertThat(cafe.isDisponivel()).isTrue();
    }

    @Test
    void leAlergenicosComOTipo() {
        Produto biscoito = buscarPeloNome("Biscoito Cream Cracker");

        assertThat(biscoito.getAlergenicos())
                .extracting(item -> item.getAlergenico().getNome() + ": " + item.getTipo())
                .containsExactlyInAnyOrder(
                        "Cereais com glúten: CONTEM",
                        "Leite: PODE_CONTER",
                        "Soja: PODE_CONTER");
    }
}
