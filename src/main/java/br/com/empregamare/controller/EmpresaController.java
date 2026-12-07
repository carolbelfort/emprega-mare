package br.com.empregamare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/empresa")
public class EmpresaController {

    // Mostra o formulario para empresas divulgarem uma vaga
    @GetMapping("/divulgar")
    public String formulario() {
        return "empresa/divulgar";
    }

    // O envio do formulario (POST) sera feito no Dia 4,
    // junto com a validacao e o salvamento no banco de dados.
}