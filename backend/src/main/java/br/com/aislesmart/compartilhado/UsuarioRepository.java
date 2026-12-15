package br.com.aislesmart.compartilhado;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Busca usuários no banco. Sem "public" de propósito: os outros módulos
 * usam o UsuarioAtual (02, seção 3; AGENTS.md).
 */
interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Consulta montada pelo nome do método: ... WHERE email = ?
    Optional<Usuario> findByEmail(String email);
}
