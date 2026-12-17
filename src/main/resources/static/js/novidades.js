// Aviso de vagas novas do Emprega Maré
//
// O que faz:
//  1. Guarda NO PROPRIO CELULAR (ou computador) da pessoa quando ela usou o site pela ultima vez.
//  2. Na proxima visita, pergunta ao servidor quantas vagas foram publicadas depois disso
//     e mostra o aviso "Tem 3 vagas novas desde a sua última visita".
//  3. Coloca a etiqueta "Nova" nos cartoes das vagas publicadas depois da ultima visita.
//
// Privacidade: nao ha cadastro e nada sobre a pessoa e guardado no servidor.
// O servidor so recebe um momento (data e hora) e devolve um numero.
//
// "localStorage" = um cantinho de memoria que o navegador da para cada site, no aparelho da pessoa.
// Ele continua guardado mesmo depois de fechar o navegador ou o app.

(function () {
  'use strict';

  // Nomes das informacoes guardadas no aparelho
  var CHAVE_ULTIMA_ATIVIDADE = 'emprega-mare:ultima-atividade'; // ultima vez que a pessoa abriu uma pagina
  var CHAVE_REFERENCIA = 'emprega-mare:referencia';              // fim da visita ANTERIOR (base para "novas")
  var CHAVE_AVISO_FECHADO = 'emprega-mare:aviso-fechado';        // a pessoa fechou o aviso desta visita

  // Uma "visita" termina depois de 30 minutos sem abrir nenhuma pagina.
  // Assim, ir da pagina inicial para a lista de vagas NAO conta como visita nova.
  var INTERVALO_NOVA_VISITA = 30 * 60 * 1000; // 30 minutos, em milissegundos

  // Le e grava no localStorage sem quebrar o site.
  // Alguns navegadores bloqueiam o localStorage (ex.: modo anonimo antigo). Nesse caso o aviso so nao aparece.
  function ler(chave) {
    try {
      return Number(window.localStorage.getItem(chave)) || 0;
    } catch (erro) {
      return 0;
    }
  }

  function gravar(chave, valor) {
    try {
      window.localStorage.setItem(chave, String(valor));
      return true;
    } catch (erro) {
      return false;
    }
  }

  // ---------- 1. Descobre a "referencia": quando terminou a visita anterior ----------
  var agora = Date.now();
  var ultimaAtividade = ler(CHAVE_ULTIMA_ATIVIDADE);
  var referencia = ler(CHAVE_REFERENCIA);

  // Passou mais de 30 minutos desde a ultima pagina aberta? Entao e uma visita nova:
  // a referencia passa a ser o fim da visita anterior.
  if (ultimaAtividade > 0 && agora - ultimaAtividade > INTERVALO_NOVA_VISITA) {
    referencia = ultimaAtividade;
    gravar(CHAVE_REFERENCIA, referencia);
  }

  // Marca que a pessoa esta usando o site agora.
  // Se nao der para gravar (localStorage bloqueado), para por aqui.
  if (!gravar(CHAVE_ULTIMA_ATIVIDADE, agora)) {
    return;
  }

  // Primeira visita neste aparelho: ainda nao ha com o que comparar.
  if (referencia === 0) {
    return;
  }

  // ---------- 2. Etiqueta "Nova" nos cartoes ----------
  // Cada cartao tem data-publicada="1765900000000" (momento da publicacao, colocado pelo servidor).
  var cartoes = document.querySelectorAll('.vaga-card[data-publicada]');
  Array.prototype.forEach.call(cartoes, function (cartao) {
    var publicada = Number(cartao.getAttribute('data-publicada'));
    var etiquetas = cartao.querySelector('.etiquetas');
    if (publicada > referencia && etiquetas && !etiquetas.querySelector('.etiqueta--nova')) {
      var item = document.createElement('li');
      item.className = 'etiqueta etiqueta--nova';
      item.textContent = 'Nova';
      // Primeira etiqueta da lista: a primeira coisa que a pessoa ve (e ouve, no leitor de tela)
      etiquetas.insertBefore(item, etiquetas.firstChild);
    }
  });

  // ---------- 3. Aviso no topo ----------
  // So existe na pagina inicial e na lista de vagas.
  var aviso = document.getElementById('aviso-novidades');
  if (!aviso) {
    return;
  }

  // A pessoa ja fechou o aviso nesta visita: nao mostra de novo
  if (ler(CHAVE_AVISO_FECHADO) === referencia) {
    return;
  }

  // Pergunta ao servidor: quantas vagas foram publicadas depois da referencia?
  // Resposta: {"quantidade": 3}
  fetch('/vagas/novidades?desde=' + encodeURIComponent(referencia), { headers: { 'Accept': 'application/json' } })
    .then(function (resposta) {
      if (!resposta.ok) {
        throw new Error('Resposta ' + resposta.status);
      }
      return resposta.json();
    })
    .then(function (dados) {
      var quantidade = Number(dados && dados.quantidade) || 0;
      if (quantidade > 0) {
        mostrarAviso(quantidade);
      }
    })
    .catch(function () {
      // Sem internet ou erro no servidor: o aviso e so um extra, entao nao mostra nada.
    });

  // Monta o aviso com textos e elementos criados um a um (nada de HTML vindo de fora).
  function mostrarAviso(quantidade) {
    var caixa = document.createElement('div');
    caixa.className = 'aviso-novidades__caixa';

    var texto = document.createElement('p');
    texto.className = 'aviso-novidades__texto';
    var sino = document.createElement('span');
    sino.setAttribute('aria-hidden', 'true'); // o sino e so enfeite: o leitor de tela pula
    sino.textContent = '🔔 ';
    var destaque = document.createElement('strong');
    destaque.textContent = quantidade === 1 ? '1 vaga nova' : quantidade + ' vagas novas';
    texto.appendChild(sino);
    texto.appendChild(destaque);
    texto.appendChild(document.createTextNode(' desde a sua última visita.'));

    var acoes = document.createElement('div');
    acoes.className = 'aviso-novidades__acoes';

    var link = document.createElement('a');
    link.className = 'botao botao--destaque';
    link.href = '/vagas?novas=' + encodeURIComponent(referencia);
    link.textContent = quantidade === 1 ? 'Ver a vaga nova' : 'Ver as vagas novas';

    var fechar = document.createElement('button');
    fechar.type = 'button';
    fechar.className = 'botao botao--contorno';
    fechar.textContent = 'Fechar aviso';
    fechar.addEventListener('click', function () {
      gravar(CHAVE_AVISO_FECHADO, referencia);
      aviso.textContent = ''; // esvazia: o aviso some e para de ocupar espaco
      // O botao sumiu: leva o foco para o conteudo principal, para quem usa teclado nao se perder
      var principal = document.getElementById('conteudo');
      if (principal) {
        principal.focus();
      }
    });

    acoes.appendChild(link);
    acoes.appendChild(fechar);
    caixa.appendChild(texto);
    caixa.appendChild(acoes);

    // Colocar o conteudo dentro do role="status" faz o leitor de tela anunciar o aviso
    aviso.appendChild(caixa);
  }
})();
