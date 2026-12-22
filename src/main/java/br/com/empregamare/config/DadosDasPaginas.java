package br.com.empregamare.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// Dados que TODAS as paginas recebem, sem precisar repetir em cada controller.
// @ControllerAdvice = "conselho" que o Spring aplica a todos os controllers.
@ControllerAdvice
public class DadosDasPaginas {

    // Endereco do site, por exemplo "https://emprega-mare-production.up.railway.app".
    // Usado na "previa" do link quando alguem compartilha uma pagina no WhatsApp:
    // o WhatsApp precisa do endereco COMPLETO da imagem (logo), nao so de "/images/...".
    // No Railway o site fica atras de um intermediario (proxy); a configuracao
    // server.forward-headers-strategy=framework faz este endereco sair certo, com https.
    @ModelAttribute("urlBase")
    public String urlBase() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
    }
}
