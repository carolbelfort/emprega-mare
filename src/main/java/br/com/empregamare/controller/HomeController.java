package br.com.empregamare.controller;

import br.com.empregamare.service.VagaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final VagaService vagaService;

    // O Spring entrega o service pronto aqui (injecao de dependencia)
    public HomeController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    // Pagina inicial
    @GetMapping("/")
    public String home(Model model) {
        // As 3 vagas publicadas mais novas, para a secao "Vagas recentes"
        model.addAttribute("recentes", vagaService.buscarRecentes());

        // Procura o arquivo templates/index.html
        return "index";
    }
}