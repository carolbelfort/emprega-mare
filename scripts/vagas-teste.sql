-- =============================================================
-- Vagas FICTICIAS so para testar a pagina /vagas (Dia 3).
-- Todas tem ficticia = true e o titulo comeca com [TESTE].
-- O site mostra o aviso "Vaga ficticia (demonstracao)" nelas.
--
-- Como rodar (PowerShell, na pasta do projeto):
--   & "C:\Program Files\PostgreSQL\19\bin\psql.exe" -U postgres -h localhost -p 5433 -d emprega_mare -f scripts\vagas-teste.sql
--
-- Como apagar depois (quando o painel do admin existir):
--   DELETE FROM vaga WHERE ficticia = true AND titulo LIKE '[TESTE]%';
-- =============================================================

-- Garante que os acentos deste arquivo sejam lidos certo
SET client_encoding = 'UTF8';

INSERT INTO vaga (titulo, nome_empresa, area_profissional, descricao, requisitos,
                  escolaridade, experiencia, regiao, bairro, modalidade, tipo_contratacao,
                  salario, link_candidatura, status, origem, ficticia,
                  data_criacao, data_atualizacao, data_publicacao)
VALUES
-- 1. Baixada (inserida primeiro, mas deve aparecer por ultimo)
('[TESTE] Recepcionista', 'Clínica Exemplo', 'ATENDIMENTO',
 'Receber pacientes, agendar consultas e atender o telefone. Segunda a sexta, das 8h às 17h.',
 'Gostar de atender o público.',
 'MEDIO', 'NAO_EXIGE', 'BAIXADA', 'Duque de Caxias', 'PRESENCIAL', 'CLT',
 'R$ 1.750 + vale-transporte', 'https://example.com/vaga-teste-1', 'PUBLICADA', 'MANUAL', true,
 now(), now(), now()),

-- 2. Mare (deve aparecer primeiro)
('[TESTE] Atendente de loja', 'Comércio Exemplo', 'COMERCIO',
 'Atender clientes, organizar prateleiras e operar o caixa. Escala 6x1.',
 NULL,
 'MEDIO', 'NAO_EXIGE', 'MARE', 'Nova Holanda', 'PRESENCIAL', 'CLT',
 'R$ 1.600', 'https://example.com/vaga-teste-2', 'PUBLICADA', 'MANUAL', true,
 now(), now(), now()),

-- 3. Zona Oeste, sem salario informado (o cartao nao mostra a etiqueta de salario)
('[TESTE] Auxiliar de manutenção', 'Construtora Exemplo', 'CONSTRUCAO',
 'Pequenos reparos elétricos e hidráulicos em condomínios.',
 'Experiência com reparos.',
 'FUNDAMENTAL', 'EXIGE', 'ZONA_OESTE', 'Campo Grande', 'PRESENCIAL', 'TEMPORARIO',
 NULL, 'https://example.com/vaga-teste-3', 'PUBLICADA', 'MANUAL', true,
 now(), now(), now()),

-- 4. PENDENTE: NAO pode aparecer no site
('[TESTE] Vendedor (pendente, não deve aparecer)', 'Loja Exemplo', 'COMERCIO',
 'Esta vaga está aguardando análise e não pode aparecer na página de vagas.',
 NULL,
 'MEDIO', 'NAO_EXIGE', 'RIO', 'Centro', 'PRESENCIAL', 'CLT',
 NULL, 'https://example.com/vaga-teste-4', 'PENDENTE', 'MANUAL', true,
 now(), now(), NULL);