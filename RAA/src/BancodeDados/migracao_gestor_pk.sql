-- Migração: gestor_institucional passa a usar usuario_id como chave primária
-- (mesmo padrão de aluno, administrador e voluntário), sem a coluna "id".
-- Mantém os gestores já cadastrados. Rode UMA vez, no banco RL já existente.
USE RL;

-- 1) tira o AUTO_INCREMENT do id antigo
ALTER TABLE gestor_institucional MODIFY id INT NOT NULL;

-- 2) remove a PK antiga e a coluna id
ALTER TABLE gestor_institucional DROP PRIMARY KEY;
ALTER TABLE gestor_institucional DROP COLUMN id;

-- 3) usuario_id vira a chave primária (o UNIQUE antigo fica redundante)
ALTER TABLE gestor_institucional ADD PRIMARY KEY (usuario_id);
ALTER TABLE gestor_institucional DROP INDEX usuario_id;

-- 4) cargo e cidade passam a ser sempre informados (sem valores padrão de migração)
ALTER TABLE gestor_institucional ALTER COLUMN cargo DROP DEFAULT;
ALTER TABLE gestor_institucional ALTER COLUMN cidade_id DROP DEFAULT;
