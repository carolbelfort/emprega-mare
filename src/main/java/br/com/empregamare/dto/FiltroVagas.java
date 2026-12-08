package br.com.empregamare.dto;

import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.TipoContratacao;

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
                                         String modalidade, String contratacao, String experiencia) {
        return new FiltroVagas(
                q,
                converter(Regiao.class, regiao),
                converter(AreaProfissional.class, area),
                converter(Escolaridade.class, escolaridade),
                converter(Modalidade.class, modalidade),
                converter(TipoContratacao.class, contratacao),
                "nao".equals(experiencia));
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
                || quantidadeFiltrosExtras() > 0;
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
}