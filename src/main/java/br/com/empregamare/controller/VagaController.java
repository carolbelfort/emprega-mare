package br.com.empregamare.controller;

import br.com.empregamare.dto.FiltroVagas;
import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.enums.TipoContratacao;
import br.com.empregamare.service.VagaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/vagas")
public class VagaController {

    private final VagaService vagaService;

    // O Spring entrega o service pronto aqui (injecao de dependencia)
    public VagaController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    // Lista de vagas: responde a /vagas e tambem a /vagas?q=...&regiao=...&area=...
    // Os filtros chegam como texto (String) e o FiltroVagas converte para os enums.
    // Assim um valor invalido no endereco (ex.: ?regiao=XYZ) e ignorado, em vez de mostrar uma pagina de erro.
    @GetMapping
    public String listar(@RequestParam(name = "q", required = false) String q,
                         @RequestParam(name = "regiao", required = false) String regiao,
                         @RequestParam(name = "area", required = false) String area,
                         @RequestParam(name = "escolaridade", required = false) String escolaridade,
                         @RequestParam(name = "modalidade", required = false) String modalidade,
                         @RequestParam(name = "contratacao", required = false) String contratacao,
                         @RequestParam(name = "experiencia", required = false) String experiencia,
                         @RequestParam(name = "de", required = false) String de,
                         @RequestParam(name = "novas", required = false) String novas,
                         Model model) {

        // "novas" vem do aviso "vagas novas desde a sua última visita" (ex.: /vagas?novas=1765900000000)
        FiltroVagas filtro = FiltroVagas.doEndereco(q, regiao, area, escolaridade, modalidade, contratacao,
                experiencia, novas);

        // Busca as vagas publicadas que combinam com os filtros
        List<Vaga> vagas = vagaService.buscarPublicadas(filtro);
        model.addAttribute("vagas", vagas);

        // Devolve os filtros para a pagina, para os campos continuarem preenchidos
        model.addAttribute("filtro", filtro);
        model.addAttribute("temFiltro", filtro.temFiltro());

        // true = a pessoa chegou pelo questionario (a pagina mostra "Vagas para você")
        model.addAttribute("doQuestionario", "questionario".equals(de));

        // Opcoes dos filtros, tiradas direto dos enums (sem a opcao "Não informado", veja opcoesDoFiltro)
        model.addAttribute("regioes", opcoesDoFiltro(Regiao.values()));
        model.addAttribute("areas", opcoesDoFiltro(AreaProfissional.values()));
        model.addAttribute("escolaridades", opcoesDoFiltro(Escolaridade.values()));
        model.addAttribute("modalidades", opcoesDoFiltro(Modalidade.values()));
        model.addAttribute("tiposContratacao", opcoesDoFiltro(TipoContratacao.values()));

        // Procura o arquivo templates/vagas/lista.html
        return "vagas/lista";
    }

    // Aviso "vagas novas": /vagas/novidades?desde=1765900000000
    // O JavaScript (novidades.js) pergunta quantas vagas foram publicadas desde a ultima visita da pessoa.
    // @ResponseBody = a resposta nao e uma pagina, e so um dado: {"quantidade": 3}
    // Nenhum dado da pessoa e guardado no servidor: o momento da visita fica no celular dela.
    @GetMapping("/novidades")
    @ResponseBody
    public Map<String, Long> novidades(@RequestParam(name = "desde", required = false) String desde) {
        LocalDateTime momento = FiltroVagas.converterMomento(desde);
        long quantidade = (momento == null) ? 0 : vagaService.contarPublicadasDesde(momento);
        return Map.of("quantidade", quantidade);
    }

    // Questionario "Encontre uma oportunidade para você": /vagas/encontrar
    // So mostra a pagina com as 4 perguntas. As respostas vao para /vagas (metodo listar, acima).
    @GetMapping("/encontrar")
    public String questionario(Model model) {
        model.addAttribute("areas", opcoesDoFiltro(AreaProfissional.values()));
        model.addAttribute("regioes", opcoesDoFiltro(Regiao.values()));
        model.addAttribute("escolaridades", opcoesDoFiltro(Escolaridade.values()));
        return "vagas/encontrar";
    }

    // Pagina de uma vaga: /vagas/1, /vagas/2...
    // {id:\d+} = so aceita numeros. Assim /vagas/encontrar (Dia 5) nao cai aqui.
    @GetMapping("/{id:\\d+}")
    public String detalhe(@PathVariable("id") Long id, Model model) {

        // Se a vaga nao existir (ou nao for publica), mostra a pagina 404
        Vaga vaga = vagaService.buscarVisivelPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("vaga", vaga);

        // true = vaga encerrada: a pagina mostra um aviso e esconde o botao de candidatura
        model.addAttribute("encerrada", vaga.getStatus() == StatusVaga.ENCERRADA);

        // ---------- Compartilhar a vaga ----------
        // Endereco completo desta pagina, ex.: https://emprega-mare-production.up.railway.app/vagas/7
        String linkVaga = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .replaceQuery(null).build().toUriString();
        String resumo = resumoParaCompartilhar(vaga);
        String texto = resumo + ". Veja os detalhes e como se candidatar no Emprega Maré.";
        model.addAttribute("linkVaga", linkVaga);
        model.addAttribute("textoCompartilhar", texto);
        // Botao do WhatsApp: https://wa.me/?text=... abre o WhatsApp com a mensagem pronta
        // e a pessoa escolhe para quem mandar. O texto precisa ir "codificado" (espaco vira %20 etc.).
        model.addAttribute("linkWhatsapp", "https://wa.me/?text="
                + URLEncoder.encode(texto + " " + linkVaga, StandardCharsets.UTF_8).replace("+", "%20"));
        // Previa do link no WhatsApp (titulo e descricao que aparecem no balao da conversa)
        model.addAttribute("ogDescricao", resumo + ". Vaga gratuita no Emprega Maré: veja os detalhes e como se candidatar.");
        model.addAttribute("ogUrl", linkVaga);

        // Procura o arquivo templates/vagas/detalhe.html
        return "vagas/detalhe";
    }

    // "Vaga: Auxiliar de limpeza – Mareca (Nova Holanda)"
    // Empresa e local so entram se foram informados (nada de "Empresa não informada" na mensagem).
    private static String resumoParaCompartilhar(Vaga vaga) {
        StringBuilder resumo = new StringBuilder("Vaga: ").append(vaga.getTitulo());
        if (vaga.getNomeEmpresa() != null && !vaga.getNomeEmpresa().isBlank()) {
            resumo.append(" – ").append(vaga.getNomeEmpresa());
        }
        String local = vaga.getLocalCurto();
        if (!"Local não informado".equals(local)) {
            resumo.append(" (").append(local).append(")");
        }
        return resumo.toString();
    }

    // Tira a opcao NAO_INFORMADO da lista de um enum.
    // Ela existe para a EQUIPE cadastrar vagas incompletas, mas nao faz sentido como filtro
    // (ninguem procura "vagas com região não informada").
    // "<E extends Enum<E>>" = serve para qualquer enum (Regiao, Modalidade...).
    private static <E extends Enum<E>> List<E> opcoesDoFiltro(E[] valores) {
        return java.util.Arrays.stream(valores)
                .filter(opcao -> !opcao.name().equals("NAO_INFORMADO"))
                .toList();
    }
}
