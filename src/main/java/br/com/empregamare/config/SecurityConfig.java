package br.com.empregamare.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Paginas publicas: qualquer pessoa pode acessar sem login
                        .requestMatchers(
                                "/",
                                "/vagas/**",
                                "/empresa/**",
                                "/acessibilidade",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/icons/**",
                                "/manifest.json",
                                "/service-worker.js",
                                "/error"
                        ).permitAll()
                        // Todo o resto exige login
                        .anyRequest().authenticated()
                )
                .formLogin(Customizer.withDefaults());

        return http.build();
    }
}