package br.com.empregamare.dto;

import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.TipoContratacao;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

// Os filtros da busca de vagas (pagina /vagas), juntos num objeto so.
// Filtro vazio (null ou false) = "nao importa".
// Tambem sera usado pelo questionario "Encontre uma oportunidade para você".
public class FiltroVagas {

    private final String termo;
    private final Regiao regiao;
    private final AreaProfissional area;
    private final Escolaridade escolaridade;      // ate onde a PESSOA estudou
    private final Modalidade modalidade;
    private final TipoContratacao tipoContratacao;
    private final boolean semExperiencia;         // true = so vagas que nao pedem experiencia
    private LocalDateTime novasDesde;             // so vagas publicadas depois deste momento (aviso de vagas novas)

    public FiltroVagas(String termo, Regiao regiao, AreaProfissional area, Escolaridade escolaridade,
                       Modalidade modalidade, TipoContratacao tipoContratacao, boolean semExperiencia) {
        this.termo = (termo == null) ? null : termo.trim();
        this.regiao = regiao;
        this.area = area;
        this.escolaridade = escolaridade;
        this.modalidade = modalidade;
        this.tipoContratacao = tipoContratacao;
        this.semExperiencia = semExperiencia;
    }

    // Monta o filtro a partir do que veio no endereco (/vagas?regiao=MARE&area=...).
    // Tudo chega como texto. Se o texto nao for uma opcao valida
    // (ex.: alguem digitou ?regiao=XYZ), o filtro e ignorado, em vez de dar erro na pagina.
    public static FiltroVagas doEndereco(String q, String regiao, String area, String escolaridade,
                                         String modalidade, String contratacao, String experiencia,
                                         String novas) {
        FiltroVagas filtro = new FiltroVagas(
                q,
                converter(Regiao.class, regiao),
                converter(AreaProfissional.class, area),
                converter(Escolaridade.class, escolaridade),
                converter(Modalidade.class, modalidade),
                converter(TipoContratacao.class, contratacao),
                "nao".equals(experiencia));
        filtro.novasDesde = converterMomento(novas);
        return filtro;
    }

    // O aviso "vagas novas" manda o momento da ultima visita como um numero:
    // milissegundos desde 1/1/1970 (e assim que o JavaScript conta o tempo).
    // Aqui esse numero vira data e hora no fuso do servidor, o mesmo usado em dataPublicacao.
    // Texto que nao e numero (ou numero negativo) vira null = filtro ignorado.
    public static LocalDateTime converterMomento(String milissegundos) {
        if (milissegundos == null || milissegundos.isBlank()) {
            return null;
        }
        try {
            long valor = Long.parseLong(milissegundos.trim());
            if (valor <= 0) {
                return null;
            }
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(valor), ZoneId.systemDefault());
        } catch (NumberFormatException | java.time.DateTimeException valorInvalido) {
            return null;
        }
    }

    // Transforma o texto "MARE" no enum Regiao.MARE.
    // "<E extends Enum<E>>" = este metodo serve para QUALQUER enum (Regiao, Modalidade...).
    // Texto vazio ou que nao existe no enum vira null ("nao importa").
    private static <E extends Enum<E>> E converter(Class<E> tipo, String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, valor.trim());
        } catch (IllegalArgumentException valorInvalido) {
            return null;
        }
    }

    // true se a pessoa usou pelo menos um filtro (mostra o botao "Limpar filtros")
    public boolean temFiltro() {
        return (termo != null && !termo.isEmpty()) || regiao != null || area != null
                || novasDesde != null || quantidadeFiltrosExtras() > 0;
    }

    // Quantos filtros de "Mais filtros" estao em uso. Se for mais que zero, essa parte ja abre aberta.
    public int quantidadeFiltrosExtras() {
        int quantidade = 0;
        if (escolaridade != null) quantidade++;
        if (modalidade != null) quantidade++;
        if (tipoContratacao != null) quantidade++;
        if (semExperiencia) quantidade++;
        return quantidade;
    }

    public String getTermo() { return termo; }
    public Regiao getRegiao() { return regiao; }
    public AreaProfissional getArea() { return area; }
    public Escolaridade getEscolaridade() { return escolaridade; }
    public Modalidade getModalidade() { return modalidade; }
    public TipoContratacao getTipoContratacao() { return tipoContratacao; }
    public boolean isSemExperiencia() { return semExperiencia; }
    public LocalDateTime getNovasDesde() { return novasDesde; }
}
