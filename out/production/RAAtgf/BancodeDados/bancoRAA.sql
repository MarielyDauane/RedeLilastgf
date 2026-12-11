DROP DATABASE IF EXISTS RL;
CREATE DATABASE RL;
USE RL;


-- ---------------------------------------------------------------------
-- 2. TABELAS DE APOIO
-- ---------------------------------------------------------------------
CREATE TABLE campus (
    id_campus INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE cidade (
    id_cidade INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL
);

CREATE TABLE curso (
    id_curso  INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    campus_id INT NOT NULL,
    FOREIGN KEY (campus_id) REFERENCES campus(id_campus)
);


-- ---------------------------------------------------------------------
-- 3. CONTAS
-- ---------------------------------------------------------------------

-- Toda conta começa numa pessoa.
CREATE TABLE pessoa (
    id_pessoa INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL
);

-- Dados de login + análise do cadastro (RFA04: administração aprova/rejeita;
-- RNFA02: analisar em até 24h, por isso data_cadastro).
-- A FK de id_admin_analise -> administrador é criada logo depois da tabela
-- administrador (uma referencia a outra, então uma das duas vem por ALTER).
CREATE TABLE usuario (
    id_pessoa        INT PRIMARY KEY,
    email            VARCHAR(150) NOT NULL UNIQUE,
    senha            VARCHAR(255) NOT NULL,
    tipo             ENUM('ALUNO', 'ADMINISTRADOR', 'VOLUNTARIO', 'GESTOR_INSTITUCIONAL') NOT NULL,
    status           ENUM('PENDENTE', 'APROVADO', 'REJEITADO') NOT NULL DEFAULT 'PENDENTE',
    data_cadastro    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_admin_analise INT NULL,
    data_analise     DATETIME NULL,
    FOREIGN KEY (id_pessoa) REFERENCES pessoa(id_pessoa) ON DELETE CASCADE
);

-- Especialização: quem é administradora.
CREATE TABLE administrador (
    id_pessoa INT PRIMARY KEY,
    CONSTRAINT fk_administrador_usuario
        FOREIGN KEY (id_pessoa) REFERENCES usuario(id_pessoa)
        ON DELETE CASCADE
);

ALTER TABLE usuario
    ADD CONSTRAINT fk_usuario_admin_analise
        FOREIGN KEY (id_admin_analise) REFERENCES administrador(id_pessoa)
        ON DELETE SET NULL;

CREATE TABLE perfil (
    id_pessoa   INT PRIMARY KEY,
    nome_perfil VARCHAR(100) NOT NULL UNIQUE,
    bio         TEXT,
    foto_url    VARCHAR(255),
    telefone    VARCHAR(20) UNIQUE,
    FOREIGN KEY (id_pessoa) REFERENCES usuario(id_pessoa) ON DELETE CASCADE
);

CREATE TABLE aluno (
    id_pessoa       INT PRIMARY KEY,
    data_nascimento DATE NOT NULL,
    cidade_id       INT NOT NULL,
    curso_id        INT NOT NULL,
    FOREIGN KEY (id_pessoa) REFERENCES usuario(id_pessoa) ON DELETE CASCADE,
    FOREIGN KEY (cidade_id) REFERENCES cidade(id_cidade),
    FOREIGN KEY (curso_id)  REFERENCES curso(id_curso)
);

CREATE TABLE gestor_institucional (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL UNIQUE,
    telefone   VARCHAR(20),
    cargo      VARCHAR(100) NOT NULL DEFAULT 'Gestor',
    cidade_id  INT NOT NULL DEFAULT 1,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id_pessoa) ON DELETE CASCADE,
    FOREIGN KEY (cidade_id)  REFERENCES cidade(id_cidade)
);

-- OBS: nenhum DAO usa esta tabela hoje. Mantida para não mudar a estrutura.
CREATE TABLE perfil_gestor (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    gestor_id   INT NOT NULL UNIQUE,
    nome_perfil VARCHAR(50) NOT NULL UNIQUE,
    tipo        ENUM('Administrador', 'Voluntário', 'Aluno', 'Gestor Institucional') NOT NULL,
    cargo       VARCHAR(100),
    bio         TEXT,
    foto        LONGBLOB,
    FOREIGN KEY (gestor_id) REFERENCES gestor_institucional(id) ON DELETE CASCADE
);


-- ---------------------------------------------------------------------
-- 4. RELATOS
-- ---------------------------------------------------------------------

-- "data"       = data em que o fato aconteceu (informada pela aluna).
-- "data_envio" = quando o relato foi publicado (usada na moderação e no limite de 24h).
-- Moderação (RFA01/RFA02): guarda QUAL administradora decidiu e QUANDO.
-- (Sem CHECK exigindo o admin quando status = APROVADO/REJEITADO: o MySQL não
--  permite CHECK em coluna com FK ON DELETE SET NULL. A regra é garantida no
--  AdministradorDao, que grava status + admin + data sempre juntos.)
CREATE TABLE relato (
    id_relato          INT AUTO_INCREMENT PRIMARY KEY,
    titulo             VARCHAR(200) NOT NULL,
    descricao          TEXT NOT NULL,
    local              VARCHAR(200) NOT NULL,
    data               DATE NOT NULL,
    usuario_anonimo    BOOLEAN NOT NULL DEFAULT FALSE,
    categoria          ENUM('ASSEDIO_MORAL', 'ASSEDIO_SEXUAL', 'DISCRIMINACAO', 'OPRESSAO', 'OUTRO') NOT NULL,
    status             ENUM('PENDENTE', 'REJEITADO', 'EM_ANALISE', 'APROVADO') NOT NULL DEFAULT 'PENDENTE',
    autor_id           INT NOT NULL,
    data_envio         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_admin_moderador INT NULL,
    data_moderacao     DATETIME NULL,
    FOREIGN KEY (autor_id) REFERENCES aluno(id_pessoa),
    CONSTRAINT fk_relato_admin_moderador
        FOREIGN KEY (id_admin_moderador) REFERENCES administrador(id_pessoa)
        ON DELETE SET NULL,
    INDEX idx_relato_status      (status, data_envio),
    INDEX idx_relato_autor_envio (autor_id, data_envio)
);

CREATE TABLE comentario (
    id_comentario INT AUTO_INCREMENT PRIMARY KEY,
    texto         TEXT NOT NULL,
    anonimo       BOOLEAN NOT NULL DEFAULT FALSE,
    data_criacao  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    autor_id      INT NOT NULL,
    relato_id     INT NOT NULL,
    FOREIGN KEY (autor_id)  REFERENCES aluno(id_pessoa)  ON DELETE CASCADE,
    FOREIGN KEY (relato_id) REFERENCES relato(id_relato) ON DELETE CASCADE
);

-- RNA01: uma usuária publica no máximo 5 relatos a cada 24 horas.
DELIMITER $$
CREATE TRIGGER trg_relato_limite_24h
BEFORE INSERT ON relato
FOR EACH ROW
BEGIN
    IF (SELECT COUNT(*)
          FROM relato
         WHERE autor_id = NEW.autor_id
           AND data_envio >= NOW() - INTERVAL 24 HOUR) >= 5 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Limite atingido: no máximo 5 relatos a cada 24 horas.';
    END IF;
END$$
DELIMITER ;


-- ---------------------------------------------------------------------
-- 5. COMUNICADOS  (nascem PENDENTE; a administração aprova ou reprova)
-- ---------------------------------------------------------------------
CREATE TABLE comunicado (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    pessoa_id       INT NOT NULL,
    titulo          VARCHAR(200) NOT NULL,
    conteudo        TEXT NOT NULL,
    data_publicacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status          ENUM('PENDENTE', 'APROVADO', 'REPROVADO') NOT NULL DEFAULT 'PENDENTE',
    FOREIGN KEY (pessoa_id) REFERENCES usuario(id_pessoa)
);


-- ---------------------------------------------------------------------
-- 6. COMUNIDADES
-- ---------------------------------------------------------------------

-- nome_ativo: coluna gerada que vira NULL quando a comunidade é REPROVADA.
-- Com o índice UNIQUE, o nome só fica "ocupado" enquanto a comunidade não
-- foi reprovada (um nome reprovado pode ser usado de novo).
CREATE TABLE comunidade (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    criador_id   INT NOT NULL,
    nome         VARCHAR(100) NOT NULL,
    descricao    TEXT NOT NULL,
    status       ENUM('PENDENTE', 'APROVADO', 'REPROVADO') NOT NULL DEFAULT 'PENDENTE',
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    foto         MEDIUMBLOB NULL,
    nome_ativo   VARCHAR(100)
        GENERATED ALWAYS AS (IF(status = 'REPROVADO', NULL, nome)) VIRTUAL,
    UNIQUE INDEX uq_comunidade_nome_ativo (nome_ativo),
    FOREIGN KEY (criador_id) REFERENCES usuario(id_pessoa)
);

CREATE TABLE participacao (
    comunidade_id INT NOT NULL,
    usuario_id    INT NOT NULL,
    data_entrada  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (comunidade_id, usuario_id),
    FOREIGN KEY (comunidade_id) REFERENCES comunidade(id)     ON DELETE CASCADE,
    FOREIGN KEY (usuario_id)    REFERENCES usuario(id_pessoa) ON DELETE CASCADE
);

CREATE TABLE mensagem (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    comunidade_id INT NOT NULL,
    autor_id      INT NOT NULL,
    texto         TEXT NOT NULL,
    imagem        MEDIUMBLOB NULL,
    data_envio    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (comunidade_id) REFERENCES comunidade(id)     ON DELETE CASCADE,
    FOREIGN KEY (autor_id)      REFERENCES usuario(id_pessoa) ON DELETE CASCADE,
    INDEX idx_mensagem_comunidade (comunidade_id, id)
);


-- ---------------------------------------------------------------------
-- 7. DADOS INICIAIS
-- ---------------------------------------------------------------------

-- Marabá precisa ser o id 1: é o DEFAULT de gestor_institucional.cidade_id.
INSERT INTO cidade (nome) VALUES ('Marabá');

INSERT INTO campus (nome) VALUES
    ('Campus 1'),
    ('Campus 2'),
    ('Campus 3');

INSERT INTO curso (nome, campus_id) VALUES
    -- Campus 1
    ('Artes Visuais', 1),
    ('Ciências Biológicas', 1),
    ('Ciências Sociais', 1),
    ('Física', 1),
    ('Geografia', 1),
    ('História', 1),
    ('Letras - Inglês', 1),
    ('Letras - Língua Portuguesa', 1),
    ('Matemática', 1),
    ('Pedagogia', 1),
    ('Química', 1),
    -- Campus 2
    ('Engenharia Civil', 2),
    ('Engenharia da Computação', 2),
    ('Engenharia de Materiais', 2),
    ('Engenharia de Minas e Meio Ambiente', 2),
    ('Engenharia Elétrica', 2),
    ('Engenharia Mecânica', 2),
    ('Engenharia Química', 2),
    ('Geologia', 2),
    ('Sistemas de Informação', 2),
    -- Campus 3
    ('Administração', 3),
    ('Agronomia', 3),
    ('Ciências Contábeis', 3),
    ('Ciências Econômicas', 3),
    ('Direito', 3),
    ('Jornalismo', 3),
    ('Medicina Veterinária', 3),
    ('Psicologia', 3),
    ('Saúde Coletiva', 3),
    ('Serviço Social', 3),
    ('Zootecnia', 3);

-- Administrador inicial, para conseguir entrar no painel.
--   E-mail: admin@redelilas.com | Senha: admin123  -> TROQUE depois.
INSERT INTO pessoa (nome) VALUES ('Administração Rede Lilás');
SET @id_admin = LAST_INSERT_ID();

INSERT INTO usuario (id_pessoa, email, senha, tipo, status)
VALUES (@id_admin, 'admin@redelilas.com', 'admin123', 'ADMINISTRADOR', 'APROVADO');

INSERT INTO administrador (id_pessoa) VALUES (@id_admin);


-- ---------------------------------------------------------------------
-- 8. PENDÊNCIAS
-- ---------------------------------------------------------------------
-- Tabela "voluntario" ainda não existe (o código dos voluntários, em
-- VoluntarioDao/UsuarioDao, já a usa). Quando for criada, é aqui.
-- Isto vinha no script antigo e dava erro por a tabela não existir:
--
--   ALTER TABLE voluntario ADD COLUMN biografia TEXT;


-- ---------------------------------------------------------------------
-- 9. CONFERÊNCIA (deve mostrar: 1 cidade, 3 campus, 31 cursos, 1 administrador)
-- ---------------------------------------------------------------------
SELECT (SELECT COUNT(*) FROM cidade)        AS cidades,
       (SELECT COUNT(*) FROM campus)        AS campus,
       (SELECT COUNT(*) FROM curso)         AS cursos,
       (SELECT COUNT(*) FROM administrador) AS administradores;
