-- Execute este script no MySQL para permitir conexão sem senha
-- IMPORTANTE: Execute como administrador do MySQL

-- Opção 1: Permitir que root conecte sem senha (se já não tiver senha)
ALTER USER 'root'@'localhost' IDENTIFIED BY '';
FLUSH PRIVILEGES;

-- Opção 2: Se a opção 1 não funcionar, crie um novo usuário sem senha
-- CREATE USER 'appuser'@'localhost' IDENTIFIED BY '';
-- GRANT ALL PRIVILEGES ON projetoextensao.* TO 'appuser'@'localhost';
-- FLUSH PRIVILEGES;

-- Depois, se usar a opção 2, altere no application.properties:
-- spring.datasource.username=appuser

