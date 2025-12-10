-- ============================================
-- Script para Adicionar Médicos/Responsáveis de Saúde
-- Execute no MySQL
-- ============================================

USE projetoextensao;

-- ============================================
-- ADICIONAR NOVO MÉDICO
-- ============================================
-- Substitua os valores abaixo pelos dados do médico que deseja adicionar

INSERT INTO responsaveis_saude (email, senha, nome_completo) 
VALUES 
    ('novomedico@recanto.com', 'senha123', 'Dr. Nome do Médico')
ON DUPLICATE KEY UPDATE nome_completo = VALUES(nome_completo);

-- ============================================
-- EXEMPLOS DE MÉDICOS
-- ============================================

-- Exemplo 1: Cardiologista
INSERT INTO responsaveis_saude (email, senha, nome_completo) 
VALUES ('cardiologista@recanto.com', 'cardio123', 'Dr. Carlos Cardíaco')
ON DUPLICATE KEY UPDATE nome_completo = VALUES(nome_completo);

-- Exemplo 2: Geriatra
INSERT INTO responsaveis_saude (email, senha, nome_completo) 
VALUES ('geriatra@recanto.com', 'geriatra123', 'Dra. Ana Geriatra')
ON DUPLICATE KEY UPDATE nome_completo = VALUES(nome_completo);

-- Exemplo 3: Clínico Geral
INSERT INTO responsaveis_saude (email, senha, nome_completo) 
VALUES ('clinico@recanto.com', 'clinico123', 'Dr. Pedro Clínico')
ON DUPLICATE KEY UPDATE nome_completo = VALUES(nome_completo);

-- ============================================
-- VERIFICAR MÉDICOS CADASTRADOS
-- ============================================

SELECT id, email, nome_completo FROM responsaveis_saude;

-- ============================================
-- INSTRUÇÕES:
-- 1. Altere o email, senha e nome_completo conforme necessário
-- 2. Execute o comando INSERT
-- 3. O médico poderá fazer login com o email e senha cadastrados
-- ============================================

