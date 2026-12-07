package br.com.empregamare.repository;

import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.StatusVaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Ponte entre o Java e a tabela "vaga".
// O Spring Data cria a implementacao sozinho: nao precisamos escrever SQL.
public interface VagaRepository extends JpaRepository<Vaga, Long> {

    // O Spring le o nome do metodo e monta a consulta:
    // SELECT * FROM vaga WHERE status = ?
    List<Vaga> findByStatus(StatusVaga status);
}