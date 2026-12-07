package br.com.empregamare.repository;

import br.com.empregamare.entity.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Ponte entre o Java e a tabela "administrador".
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {

    // SELECT * FROM administrador WHERE email = ?
    // "Optional" porque o e-mail pode nao existir no banco.
    Optional<Administrador> findByEmail(String email);
}