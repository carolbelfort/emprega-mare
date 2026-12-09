// Service worker do Emprega Maré
// E um "ajudante" que o navegador instala junto com o app.
// Ele fica entre o app e a internet e decide o que fazer com cada pedido.
//
// Nossa regra e simples: SEMPRE tenta a internet primeiro (as vagas mudam todo dia).
// So quando a pessoa esta sem internet ele usa as copias guardadas:
//  - arquivos de visual (CSS, JS, imagens): usa a ultima copia;
//  - paginas: mostra a pagina "Você está sem internet" (offline.html).
// A area da equipe (/admin) e os envios de formulario NUNCA sao guardados.

// Ao mudar este arquivo, troque o numero da versao: assim as copias antigas sao apagadas.
const VERSAO = 'emprega-mare-v4';

// Arquivos guardados ja na instalacao (para a pagina sem internet funcionar)
const ARQUIVOS_BASE = [
  '/offline.html',
  '/css/style.css',
  '/js/acessibilidade.js',
  '/images/logo-emprega-mare-192.png',
  '/icons/favicon-32.png'
];

// 1. Instalacao: guarda os arquivos base
self.addEventListener('install', (evento) => {
  evento.waitUntil(
    caches.open(VERSAO)
      .then((cache) => cache.addAll(ARQUIVOS_BASE))
      .then(() => self.skipWaiting())
  );
});

// 2. Ativacao: apaga copias de versoes antigas
self.addEventListener('activate', (evento) => {
  evento.waitUntil(
    caches.keys()
      .then((nomes) => Promise.all(
        nomes.filter((nome) => nome !== VERSAO).map((nome) => caches.delete(nome))
      ))
      .then(() => self.clients.claim())
  );
});

// 3. Cada pedido do app passa por aqui
self.addEventListener('fetch', (evento) => {
  const pedido = evento.request;
  const url = new URL(pedido.url);

  // So mexemos em pedidos GET do proprio site (VLibras e fontes ficam com o navegador)
  if (pedido.method !== 'GET' || url.origin !== self.location.origin) {
    return;
  }

  // Area da equipe: nunca guardar
  if (url.pathname.startsWith('/admin')) {
    return;
  }

  // Arquivos de visual: internet primeiro; guarda uma copia; sem internet usa a copia
  if (/^\/(css|js|images|icons)\//.test(url.pathname)) {
    evento.respondWith(
      fetch(pedido)
        .then((resposta) => {
          if (resposta.ok) {
            const copia = resposta.clone();
            caches.open(VERSAO).then((cache) => cache.put(pedido, copia));
          }
          return resposta;
        })
        .catch(() => caches.match(pedido))
    );
    return;
  }

  // Paginas: internet primeiro; sem internet mostra o aviso
  if (pedido.mode === 'navigate') {
    evento.respondWith(
      fetch(pedido).catch(() => caches.match('/offline.html'))
    );
  }
});
