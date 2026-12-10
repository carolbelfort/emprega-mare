package br.com.empregamare.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;

// Regras de seguranca do site: o que e publico, o que exige login,
// como funciona a tela de login e como sair.
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Quem pode abrir cada endereco
            .authorizeHttpRequests(auth -> auth
                // Paginas publicas (qualquer pessoa)
                .requestMatchers("/", "/vagas/**", "/empresa/**", "/acessibilidade",
                        "/css/**", "/js/**", "/images/**", "/icons/**",
                        "/manifest.json", "/service-worker.js", "/offline.html", "/error").permitAll()
                // A tela de login precisa ser publica, senao ninguem consegue entrar
                .requestMatchers("/admin/login").permitAll()
                // Todo o resto de /admin: so administradores
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Qualquer outro endereco: bloqueado por padrao
                .anyRequest().authenticated()
            )

            // 2. Tela de login propria (em vez da tela padrao do Spring)
            .formLogin(form -> form
                .loginPage("/admin/login")          // GET: mostra a nossa tela
                .loginProcessingUrl("/admin/login") // POST: o Spring confere e-mail e senha
                .usernameParameter("email")         // nome do campo de e-mail no formulario
                .passwordParameter("senha")         // nome do campo de senha no formulario
                .defaultSuccessUrl("/admin", true)  // deu certo: vai para o painel
                .failureUrl("/admin/login?erro")    // deu errado: volta com aviso de erro
                .permitAll()
            )

            // 3. Sair (logout). Precisa ser um formulario POST, por seguranca.
            .logout(logout -> logout
                .logoutUrl("/admin/sair")
                .logoutSuccessUrl("/admin/login?saiu")
                .permitAll()
            )

            // 4. O que acontece quando alguem sem login tenta abrir um endereco bloqueado
            // Cabecalhos extras de seguranca enviados em toda resposta:
            // - Referrer-Policy: ao clicar no link de candidatura, o site da empresa
            //   so fica sabendo que a pessoa veio do Emprega Mare (nao qual pagina ou busca).
            // - Permissions-Policy: o site nao usa camera, microfone nem localizacao,
            //   entao o navegador bloqueia esses recursos para qualquer script.
            .headers(headers -> headers
                .referrerPolicy(ref -> ref.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicyHeader(perm -> perm.policy("camera=(), microphone=(), geolocation=(), payment=()"))
            )

            .exceptionHandling(ex -> ex
                // Em /admin: manda para a tela de login
                .defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/admin/login"),
                        PathPatternRequestMatcher.withDefaults().matcher("/admin/**"))
                // Em qualquer outro endereco: mostra a pagina 404 (pagina nao encontrada),
                // para quem digitou um endereco errado nao cair na tela da equipe
                .defaultAuthenticationEntryPointFor(
                        (request, response, erro) -> response.sendError(HttpServletResponse.SC_NOT_FOUND),
                        AnyRequestMatcher.INSTANCE)
            );

        return http.build();
    }
}
