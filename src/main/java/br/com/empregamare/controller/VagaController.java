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
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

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
                         Model model) {

        FiltroVagas filtro = FiltroVagas.doEndereco(q, regiao, area, escolaridade, modalidade, contratacao, experiencia);

        // Busca as vagas publicadas que combinam com os filtros
        List<Vaga> vagas = vagaService.buscarPublicadas(filtro);
        model.addAttribute("vagas", vagas);

        // Devolve os filtros para a pagina, para os campos continuarem preenchidos
        model.addAttribute("filtro", filtro);
        model.addAttribute("temFiltro", filtro.temFiltro());

        // true = a pessoa chegou pelo questionario (a pagina mostra "Vagas para você")
        model.addAttribute("doQuestionario", "questionario".equals(de));

        // Opcoes dos filtros, tiradas direto dos enums
        model.addAttribute("regioes", Regiao.values());
        model.addAttribute("areas", AreaProfissional.values());
        model.addAttribute("escolaridades", Escolaridade.values());
        model.addAttribute("modalidades", Modalidade.values());
        model.addAttribute("tiposContratacao", TipoContratacao.values());

        // Procura o arquivo templates/vagas/lista.html
        return "vagas/lista";
    }

    // Questionario "Encontre uma oportunidade para você": /vagas/encontrar
    // So mostra a pagina com as 4 perguntas. As respostas vao para /vagas (metodo listar, acima).
    @GetMapping("/encontrar")
    public String questionario(Model model) {
        model.addAttribute("areas", AreaProfissional.values());
        model.addAttribute("regioes", Regiao.values());
        model.addAttribute("escolaridades", Escolaridade.values());
        return "vagas/encontrar";
    }

    // Pagina de uma vaga: /vagas/1, /vagas/2...
    // {id:\d+} = so aceita numeros. Assim /vagas/encontrar nao cai aqui.
    @GetMapping("/{id:\\d+}")
    public String detalhe(@PathVariable("id") Long id, Model model) {

        // Se a vaga nao existir (ou nao for publica), mostra a pagina 404
        Vaga vaga = vagaService.buscarVisivelPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("vaga", vaga);

        // true = vaga encerrada: a pagina mostra um aviso e esconde o botao de candidatura
        model.addAttribute("encerrada", vaga.getStatus() == StatusVaga.ENCERRADA);

        // Procura o arquivo templates/vagas/detalhe.html
        return "vagas/detalhe";
    }
}