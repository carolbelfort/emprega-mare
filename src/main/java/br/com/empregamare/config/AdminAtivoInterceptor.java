package br.com.empregamare.config;

import br.com.empregamare.service.AdministradorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// Roda ANTES de cada pagina da area da equipe (/admin/...).
// Se a pessoa logada foi desativada por alguem da equipe, ela sai na hora
// (sem isso, continuaria entrando ate fechar o navegador).
@Component
public class AdminAtivoInterceptor implements HandlerInterceptor {

    private final AdministradorService administradorService;

    public AdminAtivoInterceptor(AdministradorService administradorService) {
        this.administradorService = administradorService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean logado = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);

        if (logado && !administradorService.estaAtivo(auth.getName())) {
            // Faz o mesmo que o botao "Sair": apaga a sessao e o login
            new SecurityContextLogoutHandler().logout(request, response, auth);
            response.sendRedirect(request.getContextPath() + "/admin/login?desativado");
            return false; // nao abre a pagina pedida
        }
        return true; // segue normalmente
    }
}
