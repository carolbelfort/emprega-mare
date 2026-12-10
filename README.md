# Emprega Maré

**Plataforma gratuita de divulgação de vagas de emprego para moradoras e moradores do Complexo da Maré, no Rio de Janeiro.**

🌐 **Site:** https://emprega-mare-production.up.railway.app/
📱 **App:** é o próprio site, que pode ser instalado no celular como aplicativo (PWA). Abra o link no Chrome (Android) ou no Safari (iPhone) e escolha **"Instalar app"** ou **"Adicionar à tela inicial"**.

---

## Sumário

1. [Sobre o projeto](#sobre-o-projeto)
2. [Funcionalidades](#funcionalidades)
3. [Como uma vaga chega ao site](#como-uma-vaga-chega-ao-site)
4. [Acessibilidade](#acessibilidade)
5. [Segurança e privacidade](#segurança-e-privacidade)
6. [Tecnologias](#tecnologias)
7. [Estrutura do projeto](#estrutura-do-projeto)
8. [Como rodar no seu computador](#como-rodar-no-seu-computador)
9. [Variáveis de ambiente](#variáveis-de-ambiente)
10. [Publicação (deploy)](#publicação-deploy)
11. [Integração com a Adzuna](#integração-com-a-adzuna)
12. [Fora do escopo da versão 1](#fora-do-escopo-da-versão-1)
13. [Limitações conhecidas e próximos passos](#limitações-conhecidas-e-próximos-passos)
14. [Observações para quem for manter o projeto](#observações-para-quem-for-manter-o-projeto)
15. [Créditos](#créditos)
16. [Autoria e licença](#autoria-e-licença)

---

## Sobre o projeto

O **Emprega Maré** reúne, num só lugar, oportunidades de trabalho conferidas por uma equipe, com prioridade para vagas **na Maré e nos bairros próximos**. O site foi pensado para ser simples de usar no celular e acessível para pessoas com deficiência.

O projeto é **apenas um intermediário**:

- o Emprega Maré **não faz contratações** e **não recebe currículos**;
- a candidatura é feita **diretamente no site ou no contato da empresa**, por meio de um link que aparece em cada vaga;
- o uso é **gratuito** para quem procura emprego e para quem divulga vagas.

Este repositório é o **Trabalho de Conclusão de Curso (TCC)** de Ana Carolina. O site está publicado para **uso real pela comunidade**.

---

## Funcionalidades

### Para quem procura emprego

- **Lista de vagas** com busca por palavra e filtros: região, área profissional, escolaridade, modalidade (presencial, híbrido ou remoto), tipo de contratação e vagas que não pedem experiência.
- **Questionário "Encontre uma oportunidade para você"**: algumas perguntas simples montam a busca automaticamente.
- **Ordem por proximidade**: as vagas aparecem nesta ordem de região: Maré → bairros próximos → Rio de Janeiro → Zona Oeste → Baixada Fluminense → outras.
- **Página de detalhes da vaga** com o botão de candidatura, que leva para o site ou contato da empresa.
- **Vagas encerradas** continuam abrindo, mas com um aviso de que não aceitam mais candidaturas.
- **Instalação como app (PWA)**, com uma página própria quando o celular está sem internet.

### Para empresas

- **Formulário "Divulgar vaga grátis"**, sem precisar criar conta. É obrigatório informar um e-mail de contato, e o site da empresa é opcional.
- A vaga enviada **não aparece na hora**: ela fica aguardando a conferência da equipe.

### Para a equipe (área restrita, com login)

- **Painel** com as vagas separadas por situação: pendentes, publicadas, encerradas e rejeitadas.
- **Aprovar, rejeitar, editar e encerrar** vagas.
- **Cadastrar vagas** manualmente.
- **Importar vagas da Adzuna** (busca por cargo e cidade). As vagas importadas também entram como pendentes.
- **Página "Equipe"**:
  - adicionar pessoas à equipe com uma senha provisória;
  - desativar e reativar acessos;
  - definir uma nova senha provisória para quem esqueceu a senha;
  - **"Trocar minha senha"**.

---

## Como uma vaga chega ao site

Toda vaga tem uma **origem** e uma **situação**:

| Origem | Quem cadastra |
|---|---|
| `MANUAL` | A equipe, pela área restrita |
| `EMPRESA` | A própria empresa, pelo formulário público |
| `API` | A equipe, importando da Adzuna |

| Situação | O que significa | Aparece no site? |
|---|---|---|
| `PENDENTE` | Aguardando a conferência da equipe | ❌ Não |
| `PUBLICADA` | Conferida e aprovada | ✅ Sim |
| `ENCERRADA` | Não aceita mais candidaturas | ✅ Abre com um aviso, mas sai da lista |
| `REJEITADA` | Recusada pela equipe | ❌ Não |

**Nenhuma vaga é publicada sem a conferência de uma pessoa da equipe.** Essa é a principal proteção contra vagas falsas e golpes.

---

## Acessibilidade

O site segue as **WCAG 2.2, nível AA** e o **eMAG** (Modelo de Acessibilidade em Governo Eletrônico). Os recursos são:

- **Atalhos de teclado** para pular direto para o conteúdo (**Alt+1**), o menu (**Alt+2**) e o rodapé (**Alt+4**);
- **modo de alto contraste**, que o próprio site oferece e guarda a escolha da pessoa;
- **VLibras**, o tradutor para Libras do Governo Federal;
- **fonte Atkinson Hyperlegible**, criada para facilitar a leitura de pessoas com baixa visão;
- **foco sempre visível**, para quem navega pelo teclado;
- **formulários com mensagens de erro claras**, com um resumo no topo que leva direto ao campo com problema;
- **estrutura semântica** com títulos em ordem e regiões (cabeçalho, menu, conteúdo, rodapé), para leitores de tela;
- **contraste de cores** de pelo menos 4,5:1 nos textos;
- **página adaptável**, que funciona com zoom de até 400% sem precisar rolar para os lados;
- **página "Acessibilidade"** no site, explicando os recursos.

**Testes realizados (10/12/2026):**

- **Teste automático com axe-core** em 10 telas, no tamanho de computador e de celular: **nenhuma falha de WCAG**. Houve apenas um aviso de boa prática gerado pelo widget do VLibras, que fica fora do código do projeto.
- **Testes manuais:**
  - navegação só pelo teclado;
  - zoom de 200% e 400%;
  - Lighthouse e WAVE;
  - leitor de tela;
  - celular.

  Os resultados estão no relatório de testes do TCC.

---

## Segurança e privacidade

- **Senhas** guardadas apenas como *hash* BCrypt. Elas precisam ter de 12 a 64 caracteres.
- **Área da equipe protegida por login** (Spring Security). Pessoas desativadas perdem o acesso na hora.
- **O cadastro de pessoas da equipe é fechado:** só quem já faz parte da equipe pode adicionar alguém. Isso impede que qualquer pessoa crie uma conta e publique vagas falsas.
- **Proteção CSRF** em todos os formulários.
- **HTTPS obrigatório**, com HSTS.
- **Cookie de sessão** marcado como `Secure`, `HttpOnly` e `SameSite=Lax`.
- **Cabeçalhos de segurança:**
  - `X-Frame-Options: DENY`, que impede o site de ser aberto dentro de outro site;
  - `X-Content-Type-Options: nosniff`;
  - `Referrer-Policy: strict-origin-when-cross-origin`;
  - `Permissions-Policy`, que bloqueia câmera, microfone, localização e pagamentos.
- **Nenhuma senha ou chave fica no código.** Tudo é lido de variáveis de ambiente.
- **Páginas de erro** não mostram detalhes técnicos do sistema.
- **Privacidade de quem procura emprego:** o site **não pede cadastro, não guarda currículos e não coleta dados** de candidatas e candidatos.
- Os dados de contato que a empresa informa no formulário aparecem **apenas para a equipe**, para conferir a vaga.

---

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2 (Spring MVC, Spring Data JPA, Validation, Spring Security) |
| Páginas | Thymeleaf, HTML, CSS e JavaScript (sem frameworks de front-end) |
| Banco de dados | PostgreSQL (Hibernate) |
| App | PWA (manifest + service worker) |
| Integração externa | API da Adzuna (vagas) |
| Hospedagem | Railway (aplicação, via Docker) e Neon (PostgreSQL) |
| Versionamento | Git e GitHub |

A aplicação é um **monólito**: o mesmo projeto Spring Boot gera as páginas e acessa o banco de dados.

---

## Estrutura do projeto

```
src/main/java/br/com/empregamare/
├── config/        Segurança, criação do primeiro administrador, verificação de acesso ativo
├── controller/    Recebem as requisições e escolhem a página (início, vagas, empresa, admin, equipe)
├── dto/           Dados dos formulários e da resposta da Adzuna
├── entity/        Tabelas do banco: Vaga e Administrador
├── enums/         Listas fixas: situação, origem, região, área, escolaridade, etc.
├── repository/    Consultas ao banco (Spring Data JPA)
└── service/       Regras de negócio: vagas, Adzuna, administradores, login

src/main/resources/
├── templates/     Páginas Thymeleaf (vagas, empresa, admin, fragmentos reaproveitados, erro 404)
└── static/        CSS, JavaScript, imagens, ícones, manifest.json, service-worker.js, offline.html

Dockerfile         Receita usada pelo Railway para gerar e rodar a aplicação
scripts/           Script SQL com vagas de TESTE, só para uso local (nunca em produção)
```

---

## Como rodar no seu computador

Os exemplos usam o **Windows PowerShell**.

### 1. Pré-requisitos

- **Java 21** (JDK)
- **PostgreSQL** instalado e rodando
- **Git**

### 2. Baixar o projeto

```powershell
git clone https://github.com/carolbelfort/emprega-mare.git
cd emprega-mare
```

### 3. Criar o banco de dados

Crie um banco vazio chamado `emprega_mare` no PostgreSQL, pelo pgAdmin ou pelo `psql`. **As tabelas são criadas automaticamente** quando a aplicação inicia.

### 4. Definir as variáveis de ambiente (na mesma janela do PowerShell)

```powershell
$env:DB_PASSWORD = "a-senha-do-seu-postgres"
$env:ADMIN_EMAIL = "seu-email@exemplo.com"
$env:ADMIN_SENHA = "uma-senha-com-12-caracteres-ou-mais"
```

O endereço padrão do banco é `jdbc:postgresql://localhost:5433/emprega_mare`. Se o seu PostgreSQL usa outra porta (a porta padrão do PostgreSQL é **5432**), defina também:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/emprega_mare"
```

### 5. Rodar

```powershell
.\mvnw spring-boot:run
```

Abra **http://localhost:8080** no navegador. A área da equipe fica em **http://localhost:8080/admin**.

> **Primeiro administrador:** na primeira vez que a aplicação roda com o banco vazio, ela cria uma conta de administrador com `ADMIN_EMAIL` e `ADMIN_SENHA`. Depois disso, mudar essas variáveis **não altera** a conta. Para adicionar pessoas ou trocar senhas, use a página **Equipe**.

> **Vagas de teste (opcional, só no seu computador):** o arquivo `scripts/vagas-teste.sql` cadastra vagas fictícias, marcadas com `[TESTE]`. **Nunca rode esse script no banco de produção.** Para apagá-las:
> `DELETE FROM vaga WHERE ficticia = true AND titulo LIKE '[TESTE]%';`

---

## Variáveis de ambiente

| Variável | Obrigatória? | Para que serve |
|---|---|---|
| `DB_URL` | Não (tem valor padrão local) | Endereço do PostgreSQL. Em produção: `jdbc:postgresql://HOST/BANCO?sslmode=require` |
| `DB_USERNAME` | Não (padrão `postgres`) | Usuário do banco |
| `DB_PASSWORD` | **Sim** | Senha do banco |
| `ADMIN_EMAIL` | Na primeira execução | E-mail do primeiro administrador |
| `ADMIN_SENHA` | Na primeira execução | Senha do primeiro administrador (de 12 a 64 caracteres) |
| `ADZUNA_APP_ID` | Não | Identificação da conta na API da Adzuna |
| `ADZUNA_APP_KEY` | Não | Chave da API da Adzuna. Sem as duas variáveis da Adzuna, o botão de importar fica desativado e o resto do site funciona normalmente |
| `PORT` | Não (padrão `8080`) | Porta da aplicação. O Railway define essa variável sozinho |

⚠️ **Nunca coloque senhas ou chaves no código nem nos commits.**

---

## Publicação (deploy)

- **Aplicação:** o **Railway** gera a aplicação a partir do `Dockerfile` (Java 21) e publica sozinho a cada `git push` na branch `main`.
- **Banco de dados:** PostgreSQL no **Neon** (plano gratuito).
- **Variáveis:** as variáveis da tabela acima ficam cadastradas no serviço do Railway (aba **Variables**).

> **Plano do Railway:** a conta começou no período de teste (*Trial*), que termina por volta de **07/01/2027**. Antes disso, é preciso mudar para o **plano Free** (gratuito, sem cartão de crédito) e publicar de novo. Assim, o site continua no ar para a comunidade.

---

## Integração com a Adzuna

A equipe pode buscar vagas na [Adzuna](https://www.adzuna.com.br) pelo painel. Regras seguidas pelo projeto:

- a importação só acontece quando **alguém da equipe clica no botão**;
- as vagas importadas **entram como pendentes** e só aparecem depois de conferidas. A equipe pode editar os dados antes de aprovar;
- vagas repetidas são ignoradas;
- cada vaga importada mostra a indicação **"Vaga encontrada no Adzuna"**, com link para adzuna.com.br, como exigem os termos de uso da Adzuna;
- o candidato é levado ao anúncio na Adzuna, que leva até a empresa.

> **Atenção aos termos de uso:** a chave gratuita da API da Adzuna é destinada a **avaliação**. Para organizações acadêmicas, o período de teste é de **14 dias**. Para continuar usando a integração depois disso, é preciso combinar com a Adzuna. Os limites da chave gratuita são 25 consultas por minuto, 250 por dia, 1.000 por semana e 2.500 por mês. Se o uso da API for encerrado, os dados importados da Adzuna devem ser removidos.

---

## Fora do escopo da versão 1

Ficaram de fora por decisão do projeto:

- contas de candidatas e candidatos;
- envio ou armazenamento de currículos;
- candidatura feita dentro do site;
- qualquer tipo de cobrança;
- coleta automática de vagas de outros sites (*scraping*);
- integração com o SINE;
- aplicativo nas lojas (Play Store e App Store). O app é o PWA.

---

## Limitações conhecidas e próximos passos

- **Limite de tentativas de login:** ainda não existe. O risco é reduzido pelas senhas longas (12 ou mais caracteres) e pelo BCrypt.
- **Content-Security-Policy (CSP):** ainda não foi configurada, porque exige testes cuidadosos com o VLibras e as fontes externas.
- **Dados da Adzuna:** a API não informa escolaridade, experiência nem modalidade. O sistema tenta descobrir pelo texto, e a equipe confere antes de aprovar.
- **VLibras:** o widget do governo gera um aviso de boa prática de acessibilidade (conteúdo fora de uma região da página) que não pode ser corrigido pelo projeto.
- **Próximos passos possíveis:**
  - seção "Fale com a gente";
  - domínio próprio;
  - fotos autorizadas da comunidade;
  - alerta de vagas novas pelo canal do WhatsApp.

---

## Observações para quem for manter o projeto

- **Novos valores em listas fixas (enums):** o Hibernate cria no banco uma regra que só aceita os valores que existiam na época. Ao incluir um valor novo (por exemplo, uma nova escolaridade), é preciso apagar essa regra no banco local **e** no Neon:
  `ALTER TABLE vaga DROP CONSTRAINT nome_da_regra;`
  O nome da regra aparece na mensagem de erro.
- **Colunas novas obrigatórias** em tabelas que já têm dados precisam de um valor padrão. Sem isso, a atualização do banco de produção falha.
- **Cache do app (PWA):** ao mudar CSS ou JavaScript, aumente a versão em `static/service-worker.js` (constante `VERSAO`). Assim, os celulares baixam os arquivos novos.
- **Rotas públicas novas** precisam ser liberadas em `config/SecurityConfig.java`.

---

## Créditos

- **Mayara Rosário:** idealizadora e cocriadora do projeto, administradora do canal do Emprega Maré no WhatsApp e da curadoria das vagas.
- **Alessandra Caldeira:** equipe do projeto e curadoria das vagas.
- **Apoio:** [Instituto Florescer Caldeira](https://institutoflorescercaldeira.org.br/).
- **Canal no WhatsApp:** https://whatsapp.com/channel/0029VbDitxWAu3aQOtnpQG0m
- **Foto do topo do site:** "Complexo da Maré", de Carlos Luis M C da Cruz (09/04/2010), tirada da Linha Vermelha. **Domínio público**, disponível no [Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Complexo_mare.JPG). A foto foi recortada e recebeu tons de azul.
- **Tradução para Libras:** [VLibras](https://www.gov.br/governodigital/pt-br/vlibras), do Governo Federal.
- **Fonte:** Atkinson Hyperlegible, do Braille Institute, distribuída pelo Google Fonts.
- **Vagas importadas:** [Adzuna](https://www.adzuna.com.br).

---

## Autoria e licença

Desenvolvido por **Ana Carolina** ([@carolbelfort](https://github.com/carolbelfort)) como Trabalho de Conclusão de Curso.

O código está sob a **licença MIT**: qualquer pessoa pode usar, copiar e modificar o código, desde que mantenha o aviso de autoria. Veja o arquivo [LICENSE](LICENSE).

A licença vale para o **código**. O nome Emprega Maré, o logo oficial e a marca do Instituto Florescer Caldeira pertencem aos seus donos e não estão incluídos na licença MIT.
