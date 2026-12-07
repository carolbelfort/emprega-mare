package br.com.empregamare.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Define COMO as senhas sao embaralhadas: com o algoritmo BCrypt.
// O BCrypt e lento de proposito e usa um "sal" aleatorio,
// entao a mesma senha gera um hash diferente a cada vez.
@Configuration
public class SenhaConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}