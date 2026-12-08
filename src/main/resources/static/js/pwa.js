// App (PWA): registra o service worker e mostra o botao "Instalar o app"
(function () {
  // 1. Registra o service worker (o "ajudante" do app, ver service-worker.js)
  if ('serviceWorker' in navigator) {
    window.addEventListener('load', function () {
      navigator.serviceWorker.register('/service-worker.js').catch(function () {
        // Se falhar, o site continua funcionando normalmente (so nao vira app)
      });
    });
  }

  // 2. Botao "Instalar o app"
  // O Chrome e o Edge avisam com o evento "beforeinstallprompt" quando o site pode ser instalado.
  // So entao mostramos o botao. Em navegadores sem esse aviso (ex.: Safari do iPhone),
  // o botao continua escondido e a pessoa instala pelo menu do navegador.
  var botao = document.getElementById('botao-instalar');
  var pedidoInstalacao = null;

  window.addEventListener('beforeinstallprompt', function (evento) {
    evento.preventDefault();   // nao mostra a faixa automatica do navegador
    pedidoInstalacao = evento; // guarda para usar no clique
    if (botao) {
      botao.hidden = false;
    }
  });

  function esconderBotao() {
    if (botao && !botao.hidden) {
      // Se o foco estava no botao, leva para o rodape (o foco nao some da tela)
      var tinhaFoco = (document.activeElement === botao);
      botao.hidden = true;
      if (tinhaFoco) {
        document.getElementById('rodape').focus();
      }
    }
    pedidoInstalacao = null;
  }

  if (botao) {
    botao.addEventListener('click', function () {
      if (!pedidoInstalacao) {
        return;
      }
      pedidoInstalacao.prompt(); // abre a janela "Instalar app?" do navegador
      pedidoInstalacao.userChoice.then(esconderBotao);
    });
  }

  // Instalou (pelo botao ou pelo menu do navegador): o botao nao e mais necessario
  window.addEventListener('appinstalled', esconderBotao);
})();