package br.com.empregamare.service;

import br.com.empregamare.entity.Administrador;
import br.com.empregamare.repository.AdministradorRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

// Ensina o Spring Security a procurar administradores no NOSSO banco de dados.
// Na hora do login, o Spring chama loadUserByUsername com o e-mail digitado,
// e depois compara a senha digitada com o hash guardado (usando o BCrypt).
@Service
public class AdministradorDetailsService implements UserDetailsService {

    private final AdministradorRepository repository;

    public AdministradorDetailsService(AdministradorRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Aceita o e-mail com espacos ou letras maiusculas
        String email = (username == null) ? "" : username.trim().toLowerCase(Locale.ROOT);

        Administrador admin = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Administrador nao encontrado"));

        return User.withUsername(admin.getEmail())
                .password(admin.getSenhaHash())
                .roles("ADMIN")                 // vira a permissao "ROLE_ADMIN"
                .disabled(!admin.isAtivo())     // administrador bloqueado nao entra
                .build();
    }
}