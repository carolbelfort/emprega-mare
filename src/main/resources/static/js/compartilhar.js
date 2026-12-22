// Compartilhar uma vaga (pagina /vagas/{id})
//
// O botao do WhatsApp e um link comum e nao depende deste arquivo.
// Aqui cuidamos dos dois botoes que precisam de JavaScript:
//  - "Mais opções": abre a janela de compartilhar do proprio celular (Web Share API).
//    So aparece se o aparelho tiver essa janela (celulares Android e iPhone, Windows e Mac).
//  - "Copiar link": copia o endereco da vaga para a pessoa colar onde quiser.

(function () {
  'use strict';

  var status = document.getElementById('compartilhar-status');

  // Escreve a mensagem na area role="status" (o leitor de tela le).
  // Esvazia antes e escreve logo depois, para a mesma mensagem ser lida de novo se a pessoa clicar outra vez.
  function avisar(mensagem) {
    if (!status) {
      return;
    }
    status.textContent = '';
    window.setTimeout(function () {
      status.textContent = mensagem;
    }, 100);
  }

  // ---------- "Mais opções" ----------
  var botaoMais = document.getElementById('compartilhar-mais');
  if (botaoMais && typeof navigator.share === 'function') {
    botaoMais.hidden = false; // o aparelho tem a janela de compartilhar: mostra o botao
    botaoMais.addEventListener('click', function () {
      navigator.share({
        title: botaoMais.getAttribute('data-titulo'),
        text: botaoMais.getAttribute('data-texto'),
        url: botaoMais.getAttribute('data-link')
      }).catch(function (erro) {
        // AbortError = a pessoa fechou a janela sem compartilhar. Isso e normal, nao e erro.
        if (erro && erro.name !== 'AbortError') {
          avisar('Não deu para abrir as opções de compartilhar. Use o botão “Copiar link”.');
        }
      });
    });
  }

  // ---------- "Copiar link" ----------
  var botaoCopiar = document.getElementById('compartilhar-copiar');
  if (!botaoCopiar) {
    return;
  }
  botaoCopiar.hidden = false;

  var link = botaoCopiar.getAttribute('data-link');
  var SUCESSO = 'Link copiado! Agora é só colar na conversa ou onde você quiser.';

  // Jeito antigo de copiar, para navegadores que nao tem navigator.clipboard
  function copiarJeitoAntigo() {
    var campo = document.createElement('textarea');
    campo.value = link;
    campo.setAttribute('readonly', '');
    campo.style.position = 'fixed';
    campo.style.opacity = '0';
    document.body.appendChild(campo);
    campo.select();
    var deuCerto = false;
    try {
      deuCerto = document.execCommand('copy');
    } catch (erro) {
      deuCerto = false;
    }
    document.body.removeChild(campo);
    avisar(deuCerto ? SUCESSO : 'Não deu para copiar. O link da vaga é: ' + link);
  }

  botaoCopiar.addEventListener('click', function () {
    if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
      navigator.clipboard.writeText(link)
        .then(function () { avisar(SUCESSO); })
        .catch(copiarJeitoAntigo);
    } else {
      copiarJeitoAntigo();
    }
  });
})();
