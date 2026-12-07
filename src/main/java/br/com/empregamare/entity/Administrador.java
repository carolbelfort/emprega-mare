package br.com.empregamare.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// Pessoa da equipe que pode entrar na area administrativa
// (aprovar, recusar, editar e encerrar vagas).
// Cada objeto Administrador vira uma linha da tabela "administrador".
@Entity
@Table(name = "administrador")
public class Administrador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // O e-mail e usado para entrar. "unique" impede dois administradores com o mesmo e-mail.
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // NUNCA guardamos a senha em si: guardamos so o "hash" (a senha embaralhada pelo BCrypt).
    // Um hash do BCrypt sempre tem 60 caracteres.
    @Column(nullable = false, length = 100)
    private String senhaHash;

    // Permite bloquear um administrador sem apagar o cadastro
    @Column(nullable = false)
    private boolean ativo = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    // Roda sozinho antes de salvar pela primeira vez
    @PrePersist
    void aoCriar() {
        this.dataCriacao = LocalDateTime.now();
    }

    // ---------- Getters e setters ----------

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }
}