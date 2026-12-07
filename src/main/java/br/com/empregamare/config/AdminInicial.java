package br.com.empregamare.config;

import br.com.empregamare.entity.Administrador;
import br.com.empregamare.repository.AdministradorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

// Cria o PRIMEIRO administrador quando o programa liga.
// O e-mail e a senha vem de variaveis de ambiente (ADMIN_EMAIL e ADMIN_SENHA),
// e nunca ficam escritos no codigo nem no GitHub.
// Se ja existir algum administrador no banco, nao faz nada.
@Component
public class AdminInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final AdministradorRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;

    // ${ADMIN_EMAIL:} = le a variavel ADMIN_EMAIL; se ela nao existir, usa "" (vazio)
    public AdminInicial(AdministradorRepository repository,
                        PasswordEncoder passwordEncoder,
                        @Value("${ADMIN_EMAIL:}") String email,
                        @Value("${ADMIN_SENHA:}") String senha) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("Administrador ja cadastrado. Nada a fazer.");
            return;
        }

        if (email.isBlank() || senha.isBlank()) {
            log.warn("Nenhum administrador cadastrado. Defina as variaveis ADMIN_EMAIL e ADMIN_SENHA e reinicie.");
            return;
        }

        if (senha.length() < 12 || senha.length() > 64) {
            log.warn("ADMIN_SENHA precisa ter entre 12 e 64 caracteres. Administrador NAO foi criado.");
            return;
        }

        Administrador admin = new Administrador();
        admin.setEmail(email.trim().toLowerCase(Locale.ROOT));
        admin.setSenhaHash(passwordEncoder.encode(senha)); // guarda so o hash
        repository.save(admin);

        // Mostra so o e-mail. A senha NUNCA aparece no console.
        log.info("Administrador inicial criado: {}", admin.getEmail());
    }
}