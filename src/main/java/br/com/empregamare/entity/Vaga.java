package br.com.empregamare.entity;

import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Experiencia;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.OrigemVaga;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.enums.TipoContratacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// Uma vaga de emprego. Cada objeto Vaga vira uma linha da tabela "vaga" no PostgreSQL.
@Entity
@Table(name = "vaga")
public class Vaga {

    // ---------- Identificacao ----------

    // Numero unico da vaga, criado automaticamente pelo banco (1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------- Sobre a vaga ----------

    @Column(nullable = false, length = 100)
    private String titulo;

    // Opcional: anuncios as vezes nao dizem a empresa (no site aparece "Empresa não informada")
    @Column(length = 100)
    private String nomeEmpresa;

    // Site da empresa (opcional). Aparece na pagina da vaga.
    @Column(length = 300)
    private String siteEmpresa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AreaProfissional areaProfissional;

    @Column(nullable = false, length = 3000)
    private String descricao;

    @Column(length = 1500)
    private String requisitos; // opcional

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Escolaridade escolaridade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Experiencia experiencia;

    // ---------- Onde e como e o trabalho ----------

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Regiao regiao;

    // Opcional: anuncios as vezes nao dizem o bairro
    @Column(length = 80)
    private String bairro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Modalidade modalidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoContratacao tipoContratacao;

    @Column(length = 80)
    private String salario; // opcional, texto livre (ex.: "R$ 1.800 + VT")

    // ---------- Como se candidatar ----------

    // Duas formas, e a vaga precisa ter PELO MENOS UMA (quem confere e o formulario):
    // - link externo (site, formulario, WhatsApp): a candidatura acontece fora do Emprega Mare;
    // - texto explicando, para vagas sem link (ex.: "Levar curriculo na portaria, Rua X, 100").
    @Column(length = 500)
    private String linkCandidatura;

    @Column(length = 500)
    private String comoCandidatar;

    // ---------- Quem enviou (NUNCA aparece no site) ----------
    // Opcionais porque vagas da equipe ou de API nao tem esses dados

    @Column(length = 100)
    private String nomeResponsavel;

    @Column(length = 20)
    private String telefoneResponsavel;

    @Column(length = 150)
    private String emailResponsavel;

    // ---------- Controle interno ----------

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusVaga status = StatusVaga.PENDENTE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrigemVaga origem;

    // true = vaga de demonstracao (ficticia). O site sempre mostra esse aviso.
    @Column(nullable = false)
    private boolean ficticia = false;

    // Codigo da vaga no site de origem (ex.: o "id" do Adzuna).
    // So vagas importadas por API tem. Serve para nao importar a mesma vaga duas vezes.
    @Column(length = 100)
    private String idExterno;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    private LocalDateTime dataAtualizacao;

    private LocalDateTime dataPublicacao; // preenchida quando a equipe aprova

    // ---------- Datas automaticas ----------

    // Roda sozinho logo antes de a vaga ser salva pela primeira vez
    @PrePersist
    protected void aoCriar() {
        this.dataCriacao = LocalDateTime.now();
        this.dataAtualizacao = this.dataCriacao;
    }

    // Roda sozinho logo antes de uma vaga existente ser alterada
    @PreUpdate
    protected void aoAtualizar() {
        this.dataAtualizacao = LocalDateTime.now();
    }

    // ---------- Getters e setters ----------
    // O Spring e o Thymeleaf usam estes metodos para ler e preencher os campos

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getNomeEmpresa() {
        return nomeEmpresa;
    }

    public void setNomeEmpresa(String nomeEmpresa) {
        this.nomeEmpresa = nomeEmpresa;
    }

    public String getSiteEmpresa() {
        return siteEmpresa;
    }

    public void setSiteEmpresa(String siteEmpresa) {
        this.siteEmpresa = siteEmpresa;
    }

    public AreaProfissional getAreaProfissional() {
        return areaProfissional;
    }

    public void setAreaProfissional(AreaProfissional areaProfissional) {
        this.areaProfissional = areaProfissional;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getRequisitos() {
        return requisitos;
    }

    public void setRequisitos(String requisitos) {
        this.requisitos = requisitos;
    }

    public Escolaridade getEscolaridade() {
        return escolaridade;
    }

    public void setEscolaridade(Escolaridade escolaridade) {
        this.escolaridade = escolaridade;
    }

    public Experiencia getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(Experiencia experiencia) {
        this.experiencia = experiencia;
    }

    public Regiao getRegiao() {
        return regiao;
    }

    public void setRegiao(Regiao regiao) {
        this.regiao = regiao;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public Modalidade getModalidade() {
        return modalidade;
    }

    public void setModalidade(Modalidade modalidade) {
        this.modalidade = modalidade;
    }

    public TipoContratacao getTipoContratacao() {
        return tipoContratacao;
    }

    public void setTipoContratacao(TipoContratacao tipoContratacao) {
        this.tipoContratacao = tipoContratacao;
    }

    public String getSalario() {
        return salario;
    }

    public void setSalario(String salario) {
        this.salario = salario;
    }

    public String getLinkCandidatura() {
        return linkCandidatura;
    }

    public void setLinkCandidatura(String linkCandidatura) {
        this.linkCandidatura = linkCandidatura;
    }

    public String getComoCandidatar() {
        return comoCandidatar;
    }

    public void setComoCandidatar(String comoCandidatar) {
        this.comoCandidatar = comoCandidatar;
    }

    // ---------- Textos prontos para as paginas ----------
    // Assim as paginas nao precisam testar "esta vazio?" em todo lugar.

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    // Nome da empresa, ou um aviso quando o anuncio nao informou
    public String getNomeEmpresaExibicao() {
        return vazio(nomeEmpresa) ? "Empresa não informada" : nomeEmpresa;
    }

    // Local curto (cartao da vaga): o bairro; sem bairro, a regiao; sem nada, um aviso
    public String getLocalCurto() {
        if (!vazio(bairro)) {
            return bairro;
        }
        if (regiao != null && regiao != Regiao.NAO_INFORMADO) {
            return regiao.getDescricao();
        }
        return "Local não informado";
    }

    // Local completo (pagina da vaga e painel): "Bonsucesso (Bairros próximos à Maré)"
    public String getLocalCompleto() {
        boolean temRegiao = regiao != null && regiao != Regiao.NAO_INFORMADO;
        if (!vazio(bairro) && temRegiao) {
            return bairro + " (" + regiao.getDescricao() + ")";
        }
        return getLocalCurto();
    }

    // Momento da publicacao em milissegundos desde 1/1/1970 (o jeito que o JavaScript conta o tempo).
    // Vai no cartao da vaga (data-publicada) para o novidades.js saber se a vaga e "Nova" para a pessoa.
    public Long getPublicadaEmMillis() {
        if (dataPublicacao == null) {
            return null;
        }
        return dataPublicacao.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    // true se o link pode virar botao (so http:// ou https://, nunca "javascript:...")
    public boolean isLinkSeguro() {
        if (vazio(linkCandidatura)) {
            return false;
        }
        String link = linkCandidatura.trim().toLowerCase(java.util.Locale.ROOT);
        return link.startsWith("https://") || link.startsWith("http://");
    }

    public String getNomeResponsavel() {
        return nomeResponsavel;
    }

    public void setNomeResponsavel(String nomeResponsavel) {
        this.nomeResponsavel = nomeResponsavel;
    }

    public String getTelefoneResponsavel() {
        return telefoneResponsavel;
    }

    public void setTelefoneResponsavel(String telefoneResponsavel) {
        this.telefoneResponsavel = telefoneResponsavel;
    }

    public String getEmailResponsavel() {
        return emailResponsavel;
    }

    public void setEmailResponsavel(String emailResponsavel) {
        this.emailResponsavel = emailResponsavel;
    }

    public StatusVaga getStatus() {
        return status;
    }

    public void setStatus(StatusVaga status) {
        this.status = status;
    }

    public OrigemVaga getOrigem() {
        return origem;
    }

    public void setOrigem(OrigemVaga origem) {
        this.origem = origem;
    }

    public boolean isFicticia() {
        return ficticia;
    }

    public void setFicticia(boolean ficticia) {
        this.ficticia = ficticia;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDateTime dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public String getIdExterno() {
        return idExterno;
    }

    public void setIdExterno(String idExterno) {
        this.idExterno = idExterno;
    }
}
