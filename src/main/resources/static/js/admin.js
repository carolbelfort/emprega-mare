// Painel da equipe: pede confirmacao antes de acoes que tiram uma vaga do ar
// (recusar e encerrar). So os formularios com o atributo data-confirmar perguntam.
// A janela de confirmacao do navegador (confirm) funciona com teclado e leitor de tela.
document.addEventListener('submit', function (evento) {
  var mensagem = evento.target.getAttribute('data-confirmar');
  if (mensagem && !window.confirm(mensagem)) {
    evento.preventDefault(); // a pessoa clicou em "Cancelar": nada acontece
  }
});