package br.com.empregamare.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Liga o AdminAtivoInterceptor nas paginas da area da equipe.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAtivoInterceptor adminAtivoInterceptor;

    public WebConfig(AdminAtivoInterceptor adminAtivoInterceptor) {
        this.adminAtivoInterceptor = adminAtivoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAtivoInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login"); // a tela de login fica sempre aberta
    }
}
