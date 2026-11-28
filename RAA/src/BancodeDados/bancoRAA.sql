DROP DATABASE IF EXISTS RAA;
CREATE DATABASE RAA;
USE RAA;

CREATE TABLE campus(
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       nome VARCHAR(100) NOT NULL
);

CREATE TABLE cidade(
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       nome VARCHAR(100) NOT NULL
);

CREATE TABLE curso(
                      id  INT AUTO_INCREMENT PRIMARY KEY,
                      nome VARCHAR(100) NOT NULL,
                      campus_id INT NOT NULL,
                      FOREIGN KEY(campus_id) REFERENCES campus(id)
);

CREATE TABLE pessoa(
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       nome VARCHAR(100) NOT NULL
);

CREATE TABLE usuario(
                        pessoa_id INT PRIMARY KEY,
                        email VARCHAR(150) NOT NULL UNIQUE,
                        senha VARCHAR(255) NOT NULL,
                        tipo ENUM('ALUNO', 'ADMINISTRADOR', 'VOLUNTARIO', 'GESTOR_INSTITUCIONAL') NOT NULL,
                        FOREIGN KEY(pessoa_id) REFERENCES pessoa(id) ON DELETE CASCADE
);

CREATE TABLE aluno(
                      usuario_id INT NOT NULL PRIMARY KEY,
                      data_nascimento DATE NOT NULL,
                      cidade_id INT NOT NULL,
                      curso_id INT NOT NULL,
                      FOREIGN KEY(usuario_id) REFERENCES usuario(pessoa_id) ON DELETE CASCADE,
                      FOREIGN KEY(cidade_id) REFERENCES cidade(id),
                      FOREIGN KEY(curso_id) REFERENCES curso(id)
);

CREATE TABLE administrador(
                              usuario_id INT NOT NULL PRIMARY KEY,
                              FOREIGN KEY(usuario_id) REFERENCES usuario(pessoa_id) ON DELETE CASCADE
);

CREATE TABLE voluntario(
                           usuario_id INT NOT NULL PRIMARY KEY,
                           contato VARCHAR(150),
                           FOREIGN KEY(usuario_id) REFERENCES usuario(pessoa_id) ON DELETE CASCADE
);

CREATE TABLE relato(
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       titulo VARCHAR(200) NOT NULL,
                       descricao TEXT NOT NULL,
                       local VARCHAR(200) NOT NULL,
                       data DATE NOT NULL,
                       usuario_anonimo BOOLEAN DEFAULT FALSE,
                       categoria ENUM('ASSEDIO_MORAL', 'ASSEDIO_SEXUAL', 'DISCRIMINACAO', 'OPRESSAO', 'OUTRO') NOT NULL,
                       status ENUM('PENDENTE', 'EM_ANALISE', 'APROVADO') DEFAULT 'PENDENTE',
                       autor_id INT NOT NULL,
                       FOREIGN KEY(autor_id) REFERENCES aluno(usuario_id)
);

CREATE TABLE comentario(
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           texto TEXT NOT NULL,
                           anonimo BOOLEAN DEFAULT FALSE,
                           data DATE NOT NULL,
                           autor_id INT NOT NULL,
                           relato_id INT NOT NULL,
                           FOREIGN KEY(autor_id) REFERENCES aluno(usuario_id) ON DELETE CASCADE,
                           FOREIGN KEY(relato_id) REFERENCES relato(id) ON DELETE CASCADE
);

ALTER TABLE usuario
ADD COLUMN status ENUM('PENDENTE','APROVADO')
NOT NULL DEFAULT 'PENDENTE';

UPDATE usuario
SET status = 'APROVADO'
WHERE tipo = 'ADMINISTRADOR';

INSERT INTO cidade (nome)
VALUES ('Marabá');


INSERT INTO campus (nome)
VALUES
('Campus I'),
('Campus II'),
('Campus III');

INSERT INTO curso (nome, campus_id)
VALUES
('Engenharia da Computação', 2),
('Engenharia Mecânica', 2),
('Engenharia Elétrica', 2),
('Sistemas de Informação', 2);

CREATE TABLE gestor_institucional (
    id_gestor INT AUTO_INCREMENT PRIMARY KEY,
    id_pessoa INT NOT NULL UNIQUE,
    telefone VARCHAR(20),
    FOREIGN KEY (id_pessoa) REFERENCES usuario(pessoa_id) ON DELETE CASCADE
);


CREATE TABLE perfil_gestor (
    id_perfil INT AUTO_INCREMENT PRIMARY KEY,
    id_gestor INT NOT NULL UNIQUE,
    nome_perfil VARCHAR(50) NOT NULL UNIQUE,
    tipo ENUM('Administrador', 'Voluntário', 'Aluno', 'Gestor Institucional') NOT NULL,
    cargo VARCHAR(100),
    bio TEXT,
    foto LONGBLOB,
    FOREIGN KEY (id_gestor) REFERENCES gestor_institucional(id_gestor) ON DELETE CASCADE
);

CREATE TABLE comunicado (
    id_comunicado INT AUTO_INCREMENT PRIMARY KEY,
    id_gestor INT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    conteudo TEXT NOT NULL,
    data_publicacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_gestor) REFERENCES gestor_institucional(id_gestor)
);

CREATE TABLE comunidade (
    id_comunidade INT AUTO_INCREMENT PRIMARY KEY,
    id_pessoa INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    status ENUM('PENDENTE', 'APROVADO', 'REPROVADO') NOT NULL DEFAULT 'PENDENTE',
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    foto MEDIUMBLOB NULL,
    nome_ativo VARCHAR(100)
        GENERATED ALWAYS AS (IF(status = 'REPROVADO', NULL, nome)) VIRTUAL,
    UNIQUE INDEX uq_comunidade_nome_ativo (nome_ativo),
    FOREIGN KEY (id_pessoa) REFERENCES usuario(pessoa_id)
);


CREATE TABLE participacao (
    id_comunidade INT NOT NULL,
    id_pessoa INT NOT NULL,
    data_entrada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_comunidade, id_pessoa),
    FOREIGN KEY (id_comunidade) REFERENCES comunidade(id_comunidade) ON DELETE CASCADE,
    FOREIGN KEY (id_pessoa) REFERENCES usuario(pessoa_id) ON DELETE CASCADE
);


CREATE TABLE mensagem (
    id_mensagem INT AUTO_INCREMENT PRIMARY KEY,
    id_comunidade INT NOT NULL,
    id_pessoa INT NOT NULL,
    texto TEXT NOT NULL,
    imagem MEDIUMBLOB NULL,
    data_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_comunidade) REFERENCES comunidade(id_comunidade) ON DELETE CASCADE,
    FOREIGN KEY (id_pessoa) REFERENCES usuario(pessoa_id) ON DELETE CASCADE,
    INDEX idx_mensagem_comunidade (id_comunidade, id_mensagem)
);



