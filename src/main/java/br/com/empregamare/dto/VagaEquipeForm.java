package br.com.empregamare.dto;

import br.com.empregamare.entity.Vaga;

// Formulario da equipe: usado para CADASTRAR uma vaga nova e para EDITAR qualquer vaga.
// Herda de VagaForm todos os campos da vaga e as mesmas regras do formulario da empresa.
// Acrescenta so o que a equipe pode decidir e a empresa nao: marcar a vaga como ficticia.
// Status e origem continuam fora daqui: quem decide e o sistema (VagaService).
public class VagaEquipeForm extends VagaForm {

    // Marcado = vaga de exemplo, para teste ou demonstracao.
    // O site mostra o aviso "Vaga fictícia (demonstração)" nessas vagas.
    private boolean ficticia;

    public boolean isFicticia() { return ficticia; }
    public void setFicticia(boolean ficticia) { this.ficticia = ficticia; }

    // Cria o formulario ja preenchido com os dados de uma vaga que existe.
    // E usado quando a equipe clica em "Editar": a tela abre com tudo preenchido.
    // "static" = chamamos direto pela classe: VagaEquipeForm.de(vaga)
    public static VagaEquipeForm de(Vaga vaga) {
        VagaEquipeForm form = new VagaEquipeForm();
        form.setTitulo(vaga.getTitulo());
        form.setNomeEmpresa(vaga.getNomeEmpresa());
        form.setSiteEmpresa(vaga.getSiteEmpresa());
        form.setAreaProfissional(vaga.getAreaProfissional());
        form.setDescricao(vaga.getDescricao());
        form.setRequisitos(vaga.getRequisitos());
        form.setEscolaridade(vaga.getEscolaridade());
        form.setExperiencia(vaga.getExperiencia());
        form.setRegiao(vaga.getRegiao());
        form.setBairro(vaga.getBairro());
        form.setModalidade(vaga.getModalidade());
        form.setTipoContratacao(vaga.getTipoContratacao());
        form.setSalario(vaga.getSalario());
        form.setLinkCandidatura(vaga.getLinkCandidatura());
        form.setComoCandidatar(vaga.getComoCandidatar());
        form.setFicticia(vaga.isFicticia());
        return form;
    }
}
