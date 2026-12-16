package br.com.empregamare.service;

import br.com.empregamare.dto.AdzunaResposta;
import br.com.empregamare.dto.AdzunaResposta.Anuncio;
import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Experiencia;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.OrigemVaga;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.enums.TipoContratacao;
import br.com.empregamare.repository.VagaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.HtmlUtils;

import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

// Busca vagas na API do Adzuna e salva como PENDENTE.
// Regras:
//  - so roda quando a equipe clica no botao do painel (nada automatico);
//  - toda vaga importada entra como PENDENTE: so aparece no site depois de aprovada;
//  - a mesma vaga do Adzuna nunca e importada duas vezes (campo idExterno).
@Service
public class AdzunaService {

    private static final Logger log = LoggerFactory.getLogger(AdzunaService.class);

    // Quantas vagas cada busca traz (cada clique = 1 chamada a API)
    private static final int VAGAS_POR_BUSCA = 20;

    private final VagaRepository vagaRepository;
    private final RestClient restClient;
    private final String appId;
    private final String appKey;

    // As chaves vem do application.properties, que le as variaveis de ambiente
    // ADZUNA_APP_ID e ADZUNA_APP_KEY. Elas NUNCA ficam escritas no codigo.
    public AdzunaService(VagaRepository vagaRepository,
                         @Value("${adzuna.app-id:}") String appId,
                         @Value("${adzuna.app-key:}") String appKey,
                         @Value("${adzuna.url-base:https://api.adzuna.com/v1/api/jobs/br/search}") String urlBase) {
        this.vagaRepository = vagaRepository;
        this.appId = appId.trim();
        this.appKey = appKey.trim();

        // Tempo maximo de espera: se o Adzuna nao responder, o painel nao fica travado
        SimpleClientHttpRequestFactory tempos = new SimpleClientHttpRequestFactory();
        tempos.setConnectTimeout(Duration.ofSeconds(5));
        tempos.setReadTimeout(Duration.ofSeconds(15));

        // RestClient = a "ferramenta" do Spring para chamar outros sites/APIs
        this.restClient = RestClient.builder()
                .baseUrl(urlBase)
                .requestFactory(tempos)
                .build();
    }

    // As chaves foram configuradas? (o painel usa para mostrar ou esconder o formulario)
    public boolean estaConfigurado() {
        return !appId.isEmpty() && !appKey.isEmpty();
    }

    // Resultado de uma importacao, para a mensagem do painel
    public record Resultado(int novas, int repetidas, int ignoradas) {

        public String mensagem() {
            if (novas == 0 && repetidas == 0 && ignoradas == 0) {
                return "O Adzuna não encontrou vagas para essa busca. Tente outra palavra ou cidade.";
            }
            String texto;
            if (novas == 0) {
                texto = "Nenhuma vaga nova.";
            } else if (novas == 1) {
                texto = "1 vaga nova importada. Ela está em “Aguardando análise”: confira antes de aprovar.";
            } else {
                texto = novas + " vagas novas importadas. Elas estão em “Aguardando análise”: confira cada uma antes de aprovar.";
            }
            if (repetidas > 0) {
                texto += " " + repetidas + (repetidas == 1 ? " já tinha sido importada antes." : " já tinham sido importadas antes.");
            }
            if (ignoradas > 0) {
                texto += " " + ignoradas + (ignoradas == 1 ? " foi ignorada" : " foram ignoradas") + " por falta de título ou de link.";
            }
            return texto;
        }
    }

    // ================= Importacao =================
    // Faz a busca no Adzuna e salva as vagas novas como PENDENTE.
    // oQue = cargo ou palavra (opcional). onde = cidade (se vazio, usa "Rio de Janeiro").
    public Resultado importar(String oQue, String onde) {
        if (!estaConfigurado()) {
            throw new IllegalStateException("As chaves do Adzuna não estão configuradas. "
                    + "Crie as variáveis de ambiente ADZUNA_APP_ID e ADZUNA_APP_KEY e reinicie o sistema.");
        }

        String palavra = limparCampo(oQue);
        String cidade = limparCampo(onde);
        if (cidade == null) {
            cidade = "Rio de Janeiro";
        }

        List<Anuncio> anuncios = buscarNoAdzuna(palavra, cidade);

        int repetidas = 0;
        int ignoradas = 0;
        List<Vaga> novas = new ArrayList<>();
        Set<String> idsDestaBusca = new HashSet<>();

        for (Anuncio anuncio : anuncios) {
            // Sem codigo, sem titulo ou sem link seguro: nao da para usar
            if (vazio(anuncio.id()) || vazio(anuncio.title()) || !linkValido(anuncio.redirectUrl())) {
                ignoradas++;
                continue;
            }
            // Ja existe no banco (ou veio repetida nesta mesma busca)
            if (vagaRepository.existsByOrigemAndIdExterno(OrigemVaga.API, anuncio.id())
                    || !idsDestaBusca.add(anuncio.id())) {
                repetidas++;
                continue;
            }
            novas.add(converter(anuncio));
        }

        vagaRepository.saveAll(novas);
        log.info("Importacao Adzuna: {} novas, {} repetidas, {} ignoradas", novas.size(), repetidas, ignoradas);
        return new Resultado(novas.size(), repetidas, ignoradas);
    }

    // ================= Chamada a API =================

    private List<Anuncio> buscarNoAdzuna(String palavra, String cidade) {
        // Os valores vao como {variaveis}: assim o Spring codifica espacos e acentos do jeito certo
        Map<String, Object> valores = new HashMap<>();
        valores.put("id", appId);
        valores.put("chave", appKey);
        valores.put("cidade", cidade);
        valores.put("palavra", palavra == null ? "" : palavra);

        try {
            AdzunaResposta resposta = restClient.get()
                    .uri(endereco -> {
                        endereco.path("/1") // pagina 1
                                .queryParam("app_id", "{id}")
                                .queryParam("app_key", "{chave}")
                                .queryParam("results_per_page", VAGAS_POR_BUSCA)
                                .queryParam("where", "{cidade}")
                                .queryParam("sort_by", "date"); // mais novas primeiro
                        if (palavra != null) {
                            endereco.queryParam("what", "{palavra}");
                        }
                        return endereco.build(valores);
                    })
                    .header("Accept", "application/json")
                    .retrieve()
                    .body(AdzunaResposta.class);

            if (resposta == null || resposta.results() == null) {
                return List.of();
            }
            return resposta.results();

        } catch (RestClientResponseException erro) {
            // O Adzuna respondeu com erro. Registramos SO o codigo (a mensagem completa pode conter a chave).
            int codigo = erro.getStatusCode().value();
            log.warn("Adzuna respondeu com erro HTTP {}", codigo);
            if (codigo == 401 || codigo == 403) {
                throw new IllegalStateException("O Adzuna recusou as chaves. Confira se ADZUNA_APP_ID e ADZUNA_APP_KEY estão certas.");
            }
            if (codigo == 429) {
                throw new IllegalStateException("O limite de buscas do Adzuna foi atingido. Tente de novo mais tarde.");
            }
            throw new IllegalStateException("O Adzuna respondeu com erro (código " + codigo + "). Tente de novo mais tarde.");

        } catch (RestClientException erro) {
            // Sem internet, Adzuna fora do ar, demorou demais ou resposta em formato inesperado
            log.warn("Falha ao chamar o Adzuna: {}", erro.getClass().getSimpleName());
            throw new IllegalStateException("Não foi possível falar com o Adzuna agora. Confira a internet e tente de novo.");
        }
    }

    // ================= Conversao: anuncio do Adzuna -> Vaga =================
    // O Adzuna nao informa escolaridade, experiencia nem modalidade.
    // Por isso tentamos descobrir pelo texto. Quando o texto nao diz, a vaga fica com "Não informado"
    // (antes o sistema chutava, por exemplo, "CLT"). A equipe SEMPRE confere antes de aprovar.

    private Vaga converter(Anuncio anuncio) {
        String titulo = limparTexto(anuncio.title());
        String descricao = limparTexto(anuncio.description());
        String textoTodo = normalizar(titulo + " " + descricao);

        Vaga vaga = new Vaga();
        vaga.setTitulo(limitar(titulo, 100));
        // Sem empresa ou sem local: fica vazio, e o site mostra "Empresa não informada" / "Local não informado"
        vaga.setNomeEmpresa(limitar(textoOu(anuncio.company() == null ? null : anuncio.company().displayName(),
                null), 100));
        vaga.setDescricao(limitar(textoOu(descricao, "O site de origem não enviou a descrição. Veja os detalhes no link da vaga."), 3000));
        vaga.setBairro(limitar(textoOu(anuncio.location() == null ? null : anuncio.location().displayName(),
                null), 80));
        vaga.setRegiao(descobrirRegiao(anuncio.location()));
        vaga.setAreaProfissional(descobrirArea(anuncio.category(), textoTodo));
        vaga.setEscolaridade(descobrirEscolaridade(textoTodo));
        vaga.setExperiencia(descobrirExperiencia(textoTodo));
        vaga.setModalidade(descobrirModalidade(textoTodo));
        vaga.setTipoContratacao(descobrirContratacao(anuncio.contractType(), textoTodo));
        vaga.setLinkCandidatura(anuncio.redirectUrl().trim());

        // O salario do Adzuna pode ser estimado ou anual: nao importamos.
        // A equipe pode preencher depois de conferir no link.
        vaga.setSalario(null);

        // Decisoes que so o sistema toma
        vaga.setIdExterno(anuncio.id());
        vaga.setOrigem(OrigemVaga.API);
        vaga.setStatus(StatusVaga.PENDENTE);
        vaga.setFicticia(false);
        return vaga;
    }

    private Regiao descobrirRegiao(AdzunaResposta.Local local) {
        if (local == null) {
            return Regiao.NAO_INFORMADO;
        }
        String nome = normalizar(local.displayName());
        List<String> partes = local.area() == null ? List.of() : local.area();
        String tudo = nome + " " + normalizar(String.join(" ", partes));

        if (contemPalavra(tudo, "mare", "nova holanda", "vila do joao", "baixa do sapateiro",
                "parque uniao", "vila do pinheiro", "conjunto esperanca", "rubens vaz", "timbau")) {
            return Regiao.MARE;
        }
        if (contemPalavra(tudo, "bonsucesso", "ramos", "olaria", "penha", "manguinhos", "higienopolis",
                "benfica", "caju", "maria da graca", "ilha do governador")) {
            return Regiao.PROXIMO_MARE;
        }
        if (contemPalavra(tudo, "campo grande", "bangu", "santa cruz", "realengo", "jacarepagua",
                "barra da tijuca", "recreio", "guaratiba", "sepetiba", "padre miguel", "senador camara",
                "cosmos", "paciencia", "taquara", "vargem grande", "vargem pequena")) {
            return Regiao.ZONA_OESTE;
        }
        if (contemPalavra(tudo, "duque de caxias", "nova iguacu", "sao joao de meriti", "belford roxo",
                "nilopolis", "mesquita", "queimados", "japeri", "mage", "guapimirim", "itaguai",
                "seropedica", "paracambi")) {
            return Regiao.BAIXADA;
        }
        // "Rio de Janeiro" aparece 2 vezes quando e a cidade (estado + cidade).
        // Se aparece 1 vez so, e outra cidade do estado (ex.: Niteroi).
        long vezesRio = partes.stream().filter(p -> normalizar(p).equals("rio de janeiro")).count();
        if (vezesRio >= 2 || nome.startsWith("rio de janeiro")) {
            return Regiao.RIO;
        }
        return Regiao.OUTRA;
    }

    private AreaProfissional descobrirArea(AdzunaResposta.Categoria categoria, String texto) {
        String tag = categoria == null || categoria.tag() == null ? "" : categoria.tag();
        if (tag.startsWith("it-")) return AreaProfissional.TECNOLOGIA;
        if (tag.contains("sales") || tag.contains("retail")) return AreaProfissional.COMERCIO;
        if (tag.contains("customer")) return AreaProfissional.ATENDIMENTO;
        if (tag.contains("hospitality") || tag.contains("catering")) return AreaProfissional.ALIMENTACAO;
        if (tag.contains("cleaning")) return AreaProfissional.LIMPEZA;
        if (tag.contains("construction") || tag.contains("maintenance") || tag.contains("trade")) return AreaProfissional.CONSTRUCAO;
        if (tag.contains("logistics")) return AreaProfissional.LOGISTICA;
        if (tag.contains("healthcare") || tag.contains("social-work")) return AreaProfissional.SAUDE;
        if (tag.contains("teaching")) return AreaProfissional.EDUCACAO;
        if (tag.contains("admin") || tag.contains("accounting") || tag.startsWith("hr-")) return AreaProfissional.ADMINISTRATIVO;

        // Categoria desconhecida: tenta pelo texto
        if (contemPalavra(texto, "vendedor", "vendedora", "vendas", "caixa", "repositor", "loja")) return AreaProfissional.COMERCIO;
        if (contemPalavra(texto, "cozinha", "cozinheiro", "garcom", "garconete", "padaria", "restaurante")) return AreaProfissional.ALIMENTACAO;
        if (contemPalavra(texto, "limpeza", "faxina", "servicos gerais", "zelador")) return AreaProfissional.LIMPEZA;
        if (contemPalavra(texto, "motorista", "entregador", "estoquista", "almoxarife", "logistica")) return AreaProfissional.LOGISTICA;
        if (contemPalavra(texto, "manicure", "cabeleireiro", "cabeleireira", "estetica", "barbeiro")) return AreaProfissional.BELEZA;
        if (contemPalavra(texto, "enfermagem", "enfermeiro", "cuidador", "cuidadora", "saude")) return AreaProfissional.SAUDE;
        if (contemPalavra(texto, "pedreiro", "eletricista", "manutencao", "obra", "pintor")) return AreaProfissional.CONSTRUCAO;
        if (contemPalavra(texto, "administrativo", "auxiliar administrativo", "assistente administrativo")) return AreaProfissional.ADMINISTRATIVO;
        // Nao deu para descobrir: "Não informada" (a equipe pode corrigir antes de aprovar)
        return AreaProfissional.NAO_INFORMADO;
    }

    private Escolaridade descobrirEscolaridade(String texto) {
        if (contemPalavra(texto, "doutorado")) return Escolaridade.DOUTORADO;
        if (contemPalavra(texto, "mestrado")) return Escolaridade.MESTRADO;
        if (contemPalavra(texto, "pos graduacao", "especializacao", "mba")) return Escolaridade.POS_GRADUACAO;
        if (contemPalavra(texto, "ensino superior", "superior completo", "graduacao", "graduado", "graduada")) return Escolaridade.SUPERIOR;
        if (contemPalavra(texto, "curso tecnico", "tecnico em", "ensino tecnico")) return Escolaridade.TECNICO;
        if (contemPalavra(texto, "ensino medio", "segundo grau", "2o grau")) return Escolaridade.MEDIO;
        if (contemPalavra(texto, "ensino fundamental", "primeiro grau", "1o grau")) return Escolaridade.FUNDAMENTAL;
        return Escolaridade.NAO_INFORMADO;
    }

    private Experiencia descobrirExperiencia(String texto) {
        if (contemPalavra(texto, "sem experiencia", "nao exige experiencia", "nao e necessario experiencia",
                "primeiro emprego", "nao precisa de experiencia")) {
            return Experiencia.NAO_EXIGE;
        }
        if (contemPalavra(texto, "experiencia")) {
            return Experiencia.EXIGE;
        }
        return Experiencia.NAO_INFORMADO;
    }

    private Modalidade descobrirModalidade(String texto) {
        if (contemPalavra(texto, "hibrido", "hibrida")) return Modalidade.HIBRIDO;
        if (contemPalavra(texto, "remoto", "remota", "home office", "teletrabalho")) return Modalidade.REMOTO;
        return Modalidade.NAO_INFORMADO;
    }

    private TipoContratacao descobrirContratacao(String tipoAdzuna, String texto) {
        if (contemPalavra(texto, "jovem aprendiz", "menor aprendiz")) return TipoContratacao.JOVEM_APRENDIZ;
        if (contemPalavra(texto, "estagio", "estagiario", "estagiaria")) return TipoContratacao.ESTAGIO;
        if (contemPalavra(texto, "temporario", "temporaria")) return TipoContratacao.TEMPORARIO;
        if (contemPalavra(texto, "pj", "pessoa juridica")) return TipoContratacao.PJ;
        if (contemPalavra(texto, "autonomo", "autonoma", "freelancer")) return TipoContratacao.AUTONOMO;
        if ("contract".equals(tipoAdzuna)) return TipoContratacao.TEMPORARIO;
        return TipoContratacao.NAO_INFORMADO;
    }

    // ================= Ajudantes de texto =================

    // Tira tags HTML e codigos como &amp; e junta espacos repetidos
    private String limparTexto(String texto) {
        if (texto == null) {
            return "";
        }
        String semTags = texto.replaceAll("<[^>]*>", " ");
        return HtmlUtils.htmlUnescape(semTags).replaceAll("\\s+", " ").trim();
    }

    // Campo do formulario do painel: tira espacos; vazio vira null; no maximo 100 letras
    private String limparCampo(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return limitar(valor.trim(), 100);
    }

    // Corta textos longos para caber na coluna do banco
    private String limitar(String texto, int maximo) {
        if (texto == null || texto.length() <= maximo) { // null = "nao informado", fica como esta
            return texto;
        }
        return texto.substring(0, maximo - 1).trim() + "…";
    }

    private String textoOu(String texto, String padrao) {
        String limpo = limparTexto(texto);
        return limpo.isEmpty() ? padrao : limpo;
    }

    // So aceitamos links http:// ou https:// que caibam na coluna (500 letras)
    private boolean linkValido(String link) {
        if (link == null) {
            return false;
        }
        String l = link.trim().toLowerCase(Locale.ROOT);
        return (l.startsWith("https://") || l.startsWith("http://")) && link.trim().length() <= 500;
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    // Minusculas e sem acentos: "Maré" -> "mare", "Técnico" -> "tecnico"
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replace("º", "o").replace("°", "o");
    }

    // Procura palavras inteiras. Ex.: "mare" acha "Maré", mas nao acha "marechal".
    private boolean contemPalavra(String texto, String... palavras) {
        String t = " " + texto.replaceAll("[^a-z0-9]+", " ") + " ";
        for (String palavra : palavras) {
            if (t.contains(" " + palavra + " ")) {
                return true;
            }
        }
        return false;
    }
}