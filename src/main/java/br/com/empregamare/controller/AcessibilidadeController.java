package br.com.empregamare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AcessibilidadeController {

    // Pagina que explica os recursos de acessibilidade do site (recomendacao do eMAG)
    @GetMapping("/acessibilidade")
    public String acessibilidade() {
        // Procura o arquivo templates/acessibilidade.html
        return "acessibilidade";
    }
}