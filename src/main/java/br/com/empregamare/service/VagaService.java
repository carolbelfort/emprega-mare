package br.com.empregamare.service;

import br.com.empregamare.dto.FiltroVagas;
import br.com.empregamare.dto.VagaEmpresaForm;
import br.com.empregamare.dto.VagaEquipeForm;
import br.com.empregamare.dto.VagaForm;
import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Experiencia;
import br.com.empregamare.enums.OrigemVaga;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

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
    // Filtro vazio (null ou false) = "nao importa".
    @Transactional(readOnly = true)
    public List<Vaga> buscarPublicadas(FiltroVagas filtro) {
        String termoNormalizado = normalizar(filtro.getTermo());

        // Regra principal: so vagas PUBLICADA aparecem no site
        return vagaRepository.findByStatus(StatusVaga.PUBLICADA).stream()
                .filter(vaga -> filtro.getRegiao() == null || vaga.getRegiao() == filtro.getRegiao())
                .filter(vaga -> filtro.getArea() == null || vaga.getAreaProfissional() == filtro.getArea())
                .filter(vaga -> filtro.getModalidade() == null || vaga.getModalidade() == filtro.getModalidade())
                .filter(vaga -> filtro.getTipoContratacao() == null
                        || vaga.getTipoContratacao() == filtro.getTipoContratacao())
                // "Primeiro emprego": mostra as vagas que nao exigem experiencia
                // e tambem as que nao informaram (podem servir para a pessoa; a pagina da vaga avisa "Não informada")
                .filter(vaga -> !filtro.isSemExperiencia() || vaga.getExperiencia() == Experiencia.NAO_EXIGE
                        || vaga.getExperiencia() == Experiencia.NAO_INFORMADO)
                .filter(vaga -> filtro.getEscolaridade() == null
                        || escolaridadeAtende(vaga.getEscolaridade(), filtro.getEscolaridade()))
                .filter(vaga -> termoNormalizado.isEmpty() || contemTermo(vaga, termoNormalizado))
                // "Ver vagas novas": so as publicadas depois da ultima visita da pessoa
                .filter(vaga -> filtro.getNovasDesde() == null || publicadaDepois(vaga, filtro.getNovasDesde()))
                // Ordem: primeiro a regiao mais perto da Mare, depois as mais novas
                .sorted(Comparator
                        .comparingInt((Vaga vaga) -> vaga.getRegiao().getPrioridade())
                        .thenComparing(Vaga::getDataPublicacao,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    // A pessoa estudou ate "daPessoa". A vaga pede "exigida". A pessoa pode se candidatar?
    // Regra: mostra as vagas que pedem ATE o nivel da pessoa.
    // Curso tecnico e um caso especial: quem tem tecnico tambem tem o ensino medio,
    // mas quem tem ensino superior nao necessariamente tem curso tecnico.
    private boolean escolaridadeAtende(Escolaridade exigida, Escolaridade daPessoa) {
        if (exigida == Escolaridade.SEM_EXIGENCIA || exigida == Escolaridade.NAO_INFORMADO) {
            // vaga que nao exige escolaridade serve para todo mundo;
            // vaga que nao informou tambem aparece (pode servir; a pagina da vaga avisa "Não informada")
            return true;
        }
        return switch (daPessoa) {
            case SEM_EXIGENCIA -> false;
            // Nao acontece pelo site (essa opcao nao aparece no filtro). Se vier pelo endereco, nao filtra.
            case NAO_INFORMADO -> true;
            case FUNDAMENTAL -> exigida == Escolaridade.FUNDAMENTAL;
            case MEDIO -> exigida == Escolaridade.FUNDAMENTAL || exigida == Escolaridade.MEDIO;
            case TECNICO -> exigida == Escolaridade.FUNDAMENTAL || exigida == Escolaridade.MEDIO
                    || exigida == Escolaridade.TECNICO;
            case SUPERIOR -> exigida == Escolaridade.FUNDAMENTAL || exigida == Escolaridade.MEDIO
                    || exigida == Escolaridade.SUPERIOR;
            // Pos-graduacao, mestrado e doutorado vem DEPOIS do ensino superior:
            // cada nivel inclui o superior e os niveis anteriores (mas nao o curso tecnico).
            case POS_GRADUACAO -> exigida == Escolaridade.FUNDAMENTAL || exigida == Escolaridade.MEDIO
                    || exigida == Escolaridade.SUPERIOR || exigida == Escolaridade.POS_GRADUACAO;
            case MESTRADO -> exigida == Escolaridade.FUNDAMENTAL || exigida == Escolaridade.MEDIO
                    || exigida == Escolaridade.SUPERIOR || exigida == Escolaridade.POS_GRADUACAO
                    || exigida == Escolaridade.MESTRADO;
            case DOUTORADO -> exigida == Escolaridade.FUNDAMENTAL || exigida == Escolaridade.MEDIO
                    || exigida == Escolaridade.SUPERIOR || exigida == Escolaridade.POS_GRADUACAO
                    || exigida == Escolaridade.MESTRADO || exigida == Escolaridade.DOUTORADO;
        };
    }

    // Uma vaga que o publico pode abrir pelo link (/vagas/5).
    // PUBLICADA: aparece normalmente.
    // ENCERRADA: continua abrindo, com aviso, porque o link pode ter sido
    //            compartilhado no WhatsApp antes de a vaga fechar.
    // PENDENTE ou REJEITADA: "vazio" (a pagina mostra 404).
    @Transactional(readOnly = true)
    public Optional<Vaga> buscarVisivelPorId(Long id) {
        return vagaRepository.findById(id)
                .filter(vaga -> vaga.getStatus() == StatusVaga.PUBLICADA
                        || vaga.getStatus() == StatusVaga.ENCERRADA);
    }

    // As 3 vagas publicadas mais novas (pagina inicial)
    @Transactional(readOnly = true)
    public List<Vaga> buscarRecentes() {
        return vagaRepository.findTop3ByStatusOrderByDataPublicacaoDesc(StatusVaga.PUBLICADA);
    }

    // ================= Formularios (empresa e equipe) =================

    // Recebe a vaga enviada pelo formulario "Divulgar vaga gratis".
    // Ela SEMPRE entra como PENDENTE: so aparece no site depois que a equipe aprovar.
    @Transactional
    public Vaga receberDeEmpresa(VagaEmpresaForm form) {
        Vaga vaga = new Vaga();
        copiarCampos(form, vaga);

        // Contato de quem enviou (so a equipe ve)
        vaga.setNomeResponsavel(limpar(form.getNomeResponsavel()));
        vaga.setTelefoneResponsavel(limpar(form.getTelefoneResponsavel()));
        String email = limpar(form.getEmailResponsavel());
        vaga.setEmailResponsavel(email == null ? null : email.toLowerCase(Locale.ROOT));

        // Decisoes que so o sistema toma (a empresa nao escolhe)
        vaga.setOrigem(OrigemVaga.EMPRESA);
        vaga.setStatus(StatusVaga.PENDENTE);
        vaga.setFicticia(false);

        return vagaRepository.save(vaga);
    }

    // A equipe cadastra uma vaga pelo painel (ex.: vaga que chegou pelo WhatsApp).
    // Ela tambem entra como PENDENTE: a equipe confere na lista e clica em "Aprovar e publicar".
    // Assim existe um unico caminho para publicar, sempre com uma segunda conferencia.
    @Transactional
    public Vaga cadastrarManual(VagaEquipeForm form) {
        Vaga vaga = new Vaga();
        copiarCampos(form, vaga);
        vaga.setFicticia(form.isFicticia());
        vaga.setOrigem(OrigemVaga.MANUAL);
        vaga.setStatus(StatusVaga.PENDENTE);
        return vagaRepository.save(vaga);
    }

    // A equipe corrige uma vaga que ja existe (ex.: um link errado antes de aprovar).
    // Muda so as informacoes da vaga. NAO muda: status, origem, datas e contato de quem enviou.
    // Se a vaga estiver publicada, a correcao aparece no site na hora.
    @Transactional
    public Vaga editar(Long id, VagaEquipeForm form) {
        Vaga vaga = buscarParaEquipe(id);
        copiarCampos(form, vaga);
        vaga.setFicticia(form.isFicticia());
        return vagaRepository.save(vaga);
    }

    // Uma vaga de qualquer status, para a tela "Editar vaga"
    @Transactional(readOnly = true)
    public Vaga buscarParaEditar(Long id) {
        return buscarParaEquipe(id);
    }

    // Copia do formulario para a vaga os campos que os dois formularios tem em comum.
    // Recebe um VagaForm: funciona tanto com VagaEmpresaForm quanto com VagaEquipeForm,
    // porque os dois "sao" um VagaForm (heranca).
    private void copiarCampos(VagaForm form, Vaga vaga) {
        // Textos: tira espacos sobrando no comeco e no fim
        vaga.setTitulo(limpar(form.getTitulo()));
        vaga.setNomeEmpresa(limpar(form.getNomeEmpresa()));
        vaga.setDescricao(limpar(form.getDescricao()));
        vaga.setRequisitos(limpar(form.getRequisitos()));
        vaga.setBairro(limpar(form.getBairro()));
        vaga.setSalario(limpar(form.getSalario()));
        vaga.setLinkCandidatura(limpar(form.getLinkCandidatura()));
        vaga.setComoCandidatar(limpar(form.getComoCandidatar()));
        vaga.setSiteEmpresa(limpar(form.getSiteEmpresa()));

        // Opcoes (enums)
        vaga.setAreaProfissional(form.getAreaProfissional());
        vaga.setEscolaridade(form.getEscolaridade());
        vaga.setExperiencia(form.getExperiencia());
        vaga.setRegiao(form.getRegiao());
        vaga.setModalidade(form.getModalidade());
        vaga.setTipoContratacao(form.getTipoContratacao());
    }

    // "  texto  " vira "texto"; texto vazio vira null (o banco guarda "sem valor")
    private String limpar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }

    // ================= Painel da equipe =================

    // Vagas de um status, para o painel.
    // Pendentes: as mais antigas primeiro (fila). As outras: as mais novas primeiro.
    @Transactional(readOnly = true)
    public List<Vaga> listarParaEquipe(StatusVaga status) {
        if (status == StatusVaga.PENDENTE) {
            return vagaRepository.findByStatusOrderByIdAsc(status);
        }
        return vagaRepository.findByStatusOrderByIdDesc(status);
    }

    // Aprovar (ou publicar de novo uma vaga encerrada ou recusada).
    // A data de publicacao passa a ser agora: a vaga aparece entre as "recentes".
    @Transactional
    public Vaga aprovar(Long id) {
        Vaga vaga = buscarParaEquipe(id);
        if (vaga.getStatus() == StatusVaga.PUBLICADA) {
            throw new IllegalStateException("Esta vaga já está publicada.");
        }
        vaga.setStatus(StatusVaga.PUBLICADA);
        vaga.setDataPublicacao(LocalDateTime.now());
        return vagaRepository.save(vaga);
    }

    // Recusar: so faz sentido para vagas que ainda estao aguardando analise
    @Transactional
    public Vaga rejeitar(Long id) {
        Vaga vaga = buscarParaEquipe(id);
        if (vaga.getStatus() != StatusVaga.PENDENTE) {
            throw new IllegalStateException("Só é possível recusar vagas que estão aguardando análise.");
        }
        vaga.setStatus(StatusVaga.REJEITADA);
        return vagaRepository.save(vaga);
    }

    // Encerrar: so faz sentido para vagas publicadas
    @Transactional
    public Vaga encerrar(Long id) {
        Vaga vaga = buscarParaEquipe(id);
        if (vaga.getStatus() != StatusVaga.PUBLICADA) {
            throw new IllegalStateException("Só é possível encerrar vagas publicadas.");
        }
        vaga.setStatus(StatusVaga.ENCERRADA);
        return vagaRepository.save(vaga);
    }

    // A equipe pode ver qualquer vaga, de qualquer status
    private Vaga buscarParaEquipe(Long id) {
        return vagaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vaga não encontrada."));
    }

    // Quantas vagas foram publicadas depois de um momento (usado pelo aviso "vagas novas").
    // So conta vagas PUBLICADA: pendentes, recusadas e encerradas nunca entram.
    @Transactional(readOnly = true)
    public long contarPublicadasDesde(LocalDateTime momento) {
        return vagaRepository.findByStatus(StatusVaga.PUBLICADA).stream()
                .filter(vaga -> publicadaDepois(vaga, momento))
                .count();
    }

    // ================= Auxiliares da busca =================

    private boolean publicadaDepois(Vaga vaga, LocalDateTime momento) {
        return vaga.getDataPublicacao() != null && vaga.getDataPublicacao().isAfter(momento);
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
