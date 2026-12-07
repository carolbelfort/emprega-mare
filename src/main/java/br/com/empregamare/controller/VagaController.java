package br.com.empregamare.controller;

import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.service.VagaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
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
    // O Spring converte o texto "MARE" no enum Regiao.MARE sozinho (vazio vira null).
    @GetMapping
    public String listar(@RequestParam(name = "q", required = false) String q,
                         @RequestParam(name = "regiao", required = false) Regiao regiao,
                         @RequestParam(name = "area", required = false) AreaProfissional area,
                         Model model) {

        // Busca as vagas publicadas que combinam com os filtros
        List<Vaga> vagas = vagaService.buscarPublicadas(q, regiao, area);
        model.addAttribute("vagas", vagas);

        // Devolve os filtros para a pagina, para os campos continuarem preenchidos
        model.addAttribute("q", q);
        model.addAttribute("regiao", regiao);
        model.addAttribute("area", area);

        // Opcoes dos filtros, tiradas direto dos enums (uma lista so para tudo)
        model.addAttribute("regioes", Regiao.values());
        model.addAttribute("areas", AreaProfissional.values());

        // true se a pessoa usou pelo menos um filtro (mostra o botao "Limpar filtros")
        boolean temFiltro = StringUtils.hasText(q) || regiao != null || area != null;
        model.addAttribute("temFiltro", temFiltro);

        // Procura o arquivo templates/vagas/lista.html
        return "vagas/lista";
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

        // Procura o arquivo templates/vagas/detalhe.html
        return "vagas/detalhe";
    }
}