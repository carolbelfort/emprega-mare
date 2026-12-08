// Formularios: se a pagina voltou com erros, leva o foco para o resumo de erros.
// Assim quem usa leitor de tela ouve logo o que precisa corrigir,
// e quem usa teclado ja esta na lista de links para cada campo.
var resumoErros = document.getElementById('resumo-erros');
if (resumoErros) {
  resumoErros.focus();
}