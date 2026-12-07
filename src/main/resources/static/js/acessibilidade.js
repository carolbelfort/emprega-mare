// Alto contraste: liga/desliga e lembra a escolha da pessoa
(function () {
  var CHAVE = 'empregaMareAltoContraste';
  var raiz = document.documentElement; // a tag <html>

  function lerPreferencia() {
    try {
      return localStorage.getItem(CHAVE) === 'sim';
    } catch (erro) {
      return false; // navegador bloqueou o armazenamento: segue sem lembrar
    }
  }

  function salvarPreferencia(ligado) {
    try {
      localStorage.setItem(CHAVE, ligado ? 'sim' : 'nao');
    } catch (erro) {
      // sem armazenamento: o contraste funciona, so nao fica lembrado
    }
  }

  // 1. Aplica logo no inicio, antes de a pagina aparecer (evita "piscar")
  if (lerPreferencia()) {
    raiz.classList.add('alto-contraste');
  }

  // 2. Quando a pagina terminar de carregar, prepara o botao
  document.addEventListener('DOMContentLoaded', function () {
    var botao = document.getElementById('botao-contraste');
    if (!botao) {
      return;
    }

    botao.hidden = false; // o botao so aparece se o JavaScript funcionar
    botao.setAttribute('aria-pressed', String(raiz.classList.contains('alto-contraste')));

    botao.addEventListener('click', function () {
      var ligado = raiz.classList.toggle('alto-contraste');
      botao.setAttribute('aria-pressed', String(ligado));
      salvarPreferencia(ligado);
    });
  });
})();