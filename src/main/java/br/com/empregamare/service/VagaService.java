package br.com.empregamare.service;

import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

// Regras de negocio das vagas.
// O controller pede, o service decide e o repository busca no banco.
@Service
public class VagaService {

    private final VagaRepository vagaRepository;

    // O Spring entrega o repository pronto aqui (injecao de dependencia)
    public VagaService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    // Vagas que o publico pode ver, com os filtros da pagina /vagas.
    // Filtro vazio (null) = "nao importa".
    @Transactional(readOnly = true)
    public List<Vaga> buscarPublicadas(String termo, Regiao regiao, AreaProfissional area) {
        String termoNormalizado = normalizar(termo);

        // Regra principal: so vagas PUBLICADA aparecem no site
        return vagaRepository.findByStatus(StatusVaga.PUBLICADA).stream()
                .filter(vaga -> regiao == null || vaga.getRegiao() == regiao)
                .filter(vaga -> area == null || vaga.getAreaProfissional() == area)
                .filter(vaga -> termoNormalizado.isEmpty() || contemTermo(vaga, termoNormalizado))
                // Ordem: primeiro a regiao mais perto da Mare, depois as mais novas
                .sorted(Comparator
                        .comparingInt((Vaga vaga) -> vaga.getRegiao().getPrioridade())
                        .thenComparing(Vaga::getDataPublicacao,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    // Procura a palavra no cargo, na empresa e na descricao
    private boolean contemTermo(Vaga vaga, String termoNormalizado) {
        return normalizar(vaga.getTitulo()).contains(termoNormalizado)
                || normalizar(vaga.getNomeEmpresa()).contains(termoNormalizado)
                || normalizar(vaga.getDescricao()).contains(termoNormalizado);
    }

    // Deixa o texto em minusculas e sem acentos: "Manutenção" vira "manutencao".
    // Assim a busca funciona com ou sem acento, com maiuscula ou minuscula.
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(Locale.ROOT).trim();
    }
}