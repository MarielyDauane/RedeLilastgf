-- Aprovação de comunicados pela administração.
-- Rode UMA vez no banco que já existe (um banco novo criado pelo bancoRAA.sql já vem com a coluna).
USE RL;

-- Comunicados que já existem continuam visíveis (entram como APROVADO)...
ALTER TABLE comunicado
  ADD COLUMN status ENUM('PENDENTE', 'APROVADO', 'REPROVADO') NOT NULL DEFAULT 'APROVADO' AFTER data_publicacao;

-- ...e os novos passam a nascer PENDENTE, aguardando o administrador.
ALTER TABLE comunicado ALTER COLUMN status SET DEFAULT 'PENDENTE';
