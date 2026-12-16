package br.com.empregamare.enums;

// Escolaridade minima pedida pela vaga.
// Cada opcao tem dois textos:
//  - descricao: como aparece na VAGA ("Ensino médio");
//  - rotuloPessoa: como aparece no FILTRO, quando a pessoa diz ate onde estudou ("Ensino médio completo").
public enum Escolaridade {

    SEM_EXIGENCIA("Não exige escolaridade", "Não terminei o ensino fundamental"),
    FUNDAMENTAL("Ensino fundamental", "Ensino fundamental completo"),
    MEDIO("Ensino médio", "Ensino médio completo"),
    TECNICO("Curso técnico", "Curso técnico completo"),
    SUPERIOR("Ensino superior", "Ensino superior completo"),
    POS_GRADUACAO("Pós-graduação (especialização ou MBA)", "Pós-graduação completa (especialização ou MBA)"),
    MESTRADO("Mestrado", "Mestrado completo"),
    DOUTORADO("Doutorado", "Doutorado completo"),
    // O anuncio nao diz a escolaridade. A vaga aparece para qualquer escolaridade (pode servir para a pessoa).
    NAO_INFORMADO("Não informada", "Não informada");

    // Texto que aparece para as pessoas no site
    private final String descricao;
    private final String rotuloPessoa;

    Escolaridade(String descricao, String rotuloPessoa) {
        this.descricao = descricao;
        this.rotuloPessoa = rotuloPessoa;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getRotuloPessoa() {
        return rotuloPessoa;
    }
}
