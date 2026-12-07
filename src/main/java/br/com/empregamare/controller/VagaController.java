package br.com.empregamare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/vagas")
public class VagaController {

    // Lista de vagas: responde a /vagas e tambem a /vagas?q=...&regiao=...&area=...
    @GetMapping
    public String listar(@RequestParam(name = "q", required = false) String q,
                         @RequestParam(name = "regiao", required = false) String regiao,
                         @RequestParam(name = "area", required = false) String area,
                         Model model) {

        // Devolve os filtros para a pagina, para os campos continuarem preenchidos
        model.addAttribute("q", q);
        model.addAttribute("regiao", regiao);
        model.addAttribute("area", area);

        // true se a pessoa usou pelo menos um filtro (mostra o botao "Limpar filtros")
        boolean temFiltro = StringUtils.hasText(q)
                || StringUtils.hasText(regiao)
                || StringUtils.hasText(area);
        model.addAttribute("temFiltro", temFiltro);

        // Procura o arquivo templates/vagas/lista.html
        return "vagas/lista";
    }
}