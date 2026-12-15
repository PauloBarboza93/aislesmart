package br.com.aislesmart.compartilhado;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Confere que o usuário fixo do MVP é a Ana do seed (V3). Só lê o banco.
 */
@SpringBootTest
class UsuarioAtualTest {

    @Autowired
    private UsuarioAtual usuarioAtual;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void usuarioAtualEAAnaDoSeed() {
        Long id = usuarioAtual.id();

        Usuario usuario = usuarioRepository.findById(id).orElseThrow();
        assertThat(usuario.getNome()).isEqualTo("Ana");
        assertThat(usuario.getEmail()).isEqualTo("ana@exemplo.com");
    }
}
