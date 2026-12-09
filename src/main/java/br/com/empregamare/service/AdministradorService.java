package br.com.empregamare.service;

import br.com.empregamare.entity.Administrador;
import br.com.empregamare.repository.AdministradorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

// Regras da equipe (administradores): listar, adicionar, trocar senha, desativar e reativar.
// As senhas NUNCA sao guardadas: guardamos so o hash do BCrypt (passwordEncoder.encode).
@Service
public class AdministradorService {

    private final AdministradorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AdministradorService(AdministradorRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // "  Nome@Email.com " vira "nome@email.com" (o login tambem faz isso)
    public static String normalizarEmail(String email) {
        return (email == null) ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    // Todas as pessoas da equipe, em ordem alfabetica de e-mail
    @Transactional(readOnly = true)
    public List<Administrador> listar() {
        return repository.findAll(Sort.by("email"));
    }

    @Transactional(readOnly = true)
    public boolean emailJaExiste(String email) {
        return repository.findByEmail(normalizarEmail(email)).isPresent();
    }

    // Usado a cada pagina da area da equipe (AdminAtivoInterceptor):
    // se alguem foi desativado, perde o acesso na hora.
    @Transactional(readOnly = true)
    public boolean estaAtivo(String email) {
        return repository.findByEmail(normalizarEmail(email))
                .map(Administrador::isAtivo)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Administrador buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Essa pessoa não foi encontrada na equipe."));
    }

    // Confere se a senha digitada e a senha atual de quem esta logado
    @Transactional(readOnly = true)
    public boolean senhaConfere(String emailLogado, String senhaDigitada) {
        return repository.findByEmail(normalizarEmail(emailLogado))
                .map(admin -> passwordEncoder.matches(senhaDigitada, admin.getSenhaHash()))
                .orElse(false);
    }

    @Transactional
    public Administrador adicionar(String email, String senhaProvisoria) {
        String emailLimpo = normalizarEmail(email);
        if (repository.findByEmail(emailLimpo).isPresent()) {
            throw new IllegalArgumentException("Já existe uma pessoa na equipe com esse e-mail.");
        }
        Administrador admin = new Administrador();
        admin.setEmail(emailLimpo);
        admin.setSenhaHash(passwordEncoder.encode(senhaProvisoria));
        admin.setAtivo(true);
        return repository.save(admin);
    }

    // A propria pessoa troca a senha (o controller ja conferiu a senha atual)
    @Transactional
    public void trocarPropriaSenha(String emailLogado, String novaSenha) {
        Administrador admin = repository.findByEmail(normalizarEmail(emailLogado))
                .orElseThrow(() -> new IllegalArgumentException("Administrador não encontrado."));
        admin.setSenhaHash(passwordEncoder.encode(novaSenha));
        repository.save(admin);
    }

    // Alguem da equipe define uma senha provisoria para OUTRA pessoa (ex.: ela esqueceu a senha).
    // Para a propria senha existe "Trocar minha senha", que pede a senha atual.
    @Transactional
    public Administrador redefinirSenha(Long id, String novaSenha, String emailLogado) {
        Administrador admin = buscar(id);
        if (admin.getEmail().equals(normalizarEmail(emailLogado))) {
            throw new IllegalStateException("Para mudar a sua própria senha, use “Trocar minha senha”.");
        }
        admin.setSenhaHash(passwordEncoder.encode(novaSenha));
        return repository.save(admin);
    }

    // Ninguem desativa a si mesmo: assim a area da equipe nunca fica sem nenhuma pessoa ativa.
    @Transactional
    public Administrador desativar(Long id, String emailLogado) {
        Administrador admin = buscar(id);
        if (admin.getEmail().equals(normalizarEmail(emailLogado))) {
            throw new IllegalStateException("Você não pode desativar o seu próprio acesso.");
        }
        admin.setAtivo(false);
        return repository.save(admin);
    }

    @Transactional
    public Administrador reativar(Long id) {
        Administrador admin = buscar(id);
        admin.setAtivo(true);
        return repository.save(admin);
    }
}
