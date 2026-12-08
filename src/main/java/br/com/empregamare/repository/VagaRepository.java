package br.com.empregamare.repository;

import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.OrigemVaga;
import br.com.empregamare.enums.StatusVaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Ponte entre o Java e a tabela "vaga".
// O Spring Data cria a implementacao sozinho: nao precisamos escrever SQL.
public interface VagaRepository extends JpaRepository<Vaga, Long> {

    // O Spring le o nome do metodo e monta a consulta:
    // SELECT * FROM vaga WHERE status = ?
    List<Vaga> findByStatus(StatusVaga status);

    // "Top3" = so as 3 primeiras; "OrderByDataPublicacaoDesc" = das mais novas para as mais antigas
    // SELECT * FROM vaga WHERE status = ? ORDER BY data_publicacao DESC LIMIT 3
    List<Vaga> findTop3ByStatusOrderByDataPublicacaoDesc(StatusVaga status);

    // Para o painel da equipe:
    // "OrderByIdAsc"  = das mais antigas para as mais novas (fila: quem chegou primeiro e analisado primeiro)
    // "OrderByIdDesc" = das mais novas para as mais antigas
    List<Vaga> findByStatusOrderByIdAsc(StatusVaga status);

    List<Vaga> findByStatusOrderByIdDesc(StatusVaga status);

    // Para a importacao do Adzuna: ja existe uma vaga dessa origem com esse codigo?
    // SELECT COUNT(*) > 0 FROM vaga WHERE origem = ? AND id_externo = ?
    boolean existsByOrigemAndIdExterno(OrigemVaga origem, String idExterno);
}