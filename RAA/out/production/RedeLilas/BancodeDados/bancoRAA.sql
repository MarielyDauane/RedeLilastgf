CREATE DATABASE RL;
USE RL;

CREATE TABLE campus (
                        id_campus INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE cidade (
                        id_cidade INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL
);

CREATE TABLE curso (
                       id_curso INT AUTO_INCREMENT PRIMARY KEY,
                       nome VARCHAR(100) NOT NULL,
                       campus_id INT NOT NULL,
                       FOREIGN KEY (campus_id) REFERENCES campus(id_campus)
);


CREATE TABLE pessoa (
                        id_pessoa INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL
);

CREATE TABLE usuario (
                         id_pessoa INT PRIMARY KEY,
                         email VARCHAR(150) NOT NULL UNIQUE,
                         senha VARCHAR(255) NOT NULL,
                         tipo ENUM('ALUNO', 'ADMINISTRADOR', 'VOLUNTARIO', 'GESTOR_INSTITUCIONAL') NOT NULL,
                         status ENUM('PENDENTE','APROVADO') NOT NULL DEFAULT 'PENDENTE',
                         FOREIGN KEY (id_pessoa) REFERENCES pessoa(id_pessoa) ON DELETE CASCADE
);

CREATE TABLE perfil (
                        id_pessoa INT PRIMARY KEY,
                        nome_perfil VARCHAR(100) NOT NULL UNIQUE,
                        bio TEXT,
                        foto_url VARCHAR(255),
                        telefone VARCHAR(20) UNIQUE,
                        FOREIGN KEY (id_pessoa) REFERENCES usuario(id_pessoa) ON DELETE CASCADE
);

CREATE TABLE aluno (
                       id_pessoa INT PRIMARY KEY,
                       data_nascimento DATE NOT NULL,
                       cidade_id INT NOT NULL,
                       curso_id INT NOT NULL,
                       FOREIGN KEY (id_pessoa) REFERENCES usuario(id_pessoa) ON DELETE CASCADE,
                       FOREIGN KEY (cidade_id) REFERENCES cidade(id_cidade),
                       FOREIGN KEY (curso_id) REFERENCES curso(id_curso)
);

CREATE TABLE relato (
                        id_relato INT AUTO_INCREMENT PRIMARY KEY,
                        titulo VARCHAR(200) NOT NULL,
                        descricao TEXT NOT NULL,
                        local VARCHAR(200) NOT NULL,
                        data DATE NOT NULL,
                        usuario_anonimo BOOLEAN NOT NULL DEFAULT FALSE,
                        categoria ENUM('ASSEDIO_MORAL', 'ASSEDIO_SEXUAL', 'DISCRIMINACAO', 'OPRESSAO', 'OUTRO') NOT NULL,
                        status ENUM('PENDENTE', 'REJEITADO', 'EM_ANALISE', 'APROVADO') NOT NULL DEFAULT 'PENDENTE',
                        autor_id INT NOT NULL,
                        FOREIGN KEY (autor_id) REFERENCES aluno(id_pessoa)
);
CREATE TABLE comentario (
                            id_comentario INT AUTO_INCREMENT PRIMARY KEY,
                            texto TEXT NOT NULL,
                            anonimo BOOLEAN NOT NULL DEFAULT FALSE,
                            data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            autor_id INT NOT NULL,
                            relato_id INT NOT NULL,
                            FOREIGN KEY (autor_id) REFERENCES aluno(id_pessoa) ON DELETE CASCADE,
                            FOREIGN KEY (relato_id) REFERENCES relato(id_relato) ON DELETE CASCADE
);

CREATE TABLE gestor_institucional (
                                      id INT AUTO_INCREMENT PRIMARY KEY,
                                      usuario_id INT NOT NULL UNIQUE,
                                      telefone VARCHAR(20),
                                      FOREIGN KEY (usuario_id) REFERENCES usuario(id_pessoa) ON DELETE CASCADE
);


CREATE TABLE perfil_gestor (
                               id INT AUTO_INCREMENT PRIMARY KEY,
                               gestor_id INT NOT NULL UNIQUE,
                               nome_perfil VARCHAR(50) NOT NULL UNIQUE,
                               tipo ENUM('Administrador', 'Voluntário', 'Aluno', 'Gestor Institucional') NOT NULL,
                               cargo VARCHAR(100),
                               bio TEXT,
                               foto LONGBLOB,
                               FOREIGN KEY (gestor_id) REFERENCES gestor_institucional(id) ON DELETE CASCADE
);

CREATE TABLE comunicado (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            pessoa_id INT NOT NULL,
                            titulo VARCHAR(200) NOT NULL,
                            conteudo TEXT NOT NULL,
                            data_publicacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (pessoa_id) REFERENCES usuario(id_pessoa)
);

CREATE TABLE comunidade (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            criador_id INT NOT NULL,
                            nome VARCHAR(100) NOT NULL,
                            descricao TEXT NOT NULL,
                            status ENUM('PENDENTE', 'APROVADO', 'REPROVADO') NOT NULL DEFAULT 'PENDENTE',
                            data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            foto MEDIUMBLOB NULL,
                            nome_ativo VARCHAR(100)
                                GENERATED ALWAYS AS (IF(status = 'REPROVADO', NULL, nome)) VIRTUAL,
                            UNIQUE INDEX uq_comunidade_nome_ativo (nome_ativo),
                            FOREIGN KEY (criador_id) REFERENCES usuario(id_pessoa)
);


CREATE TABLE participacao (
                              comunidade_id INT NOT NULL,
                              usuario_id INT NOT NULL,
                              data_entrada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              PRIMARY KEY (comunidade_id, usuario_id),
                              FOREIGN KEY (comunidade_id) REFERENCES comunidade(id) ON DELETE CASCADE,
                              FOREIGN KEY (usuario_id) REFERENCES usuario(id_pessoa) ON DELETE CASCADE
);

CREATE TABLE mensagem (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          comunidade_id INT NOT NULL,
                          autor_id INT NOT NULL,
                          texto TEXT NOT NULL,
                          imagem MEDIUMBLOB NULL,
                          data_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          FOREIGN KEY (comunidade_id) REFERENCES comunidade(id) ON DELETE CASCADE,
                          FOREIGN KEY (autor_id) REFERENCES usuario(id_pessoa) ON DELETE CASCADE,
                          INDEX idx_mensagem_comunidade (comunidade_id, id)
);
CREATE TABLE voluntario(
                           usuario_id INT NOT NULL PRIMARY KEY,
                           contato VARCHAR(150),
                           apresentacao TEXT,
                           FOREIGN KEY(usuario_id) REFERENCES usuario(id_pessoa) ON DELETE CASCADE
);



SET SQL_SAFE_UPDATES = 0;

UPDATE usuario
SET status = 'APROVADO'
WHERE tipo = 'ADMINISTRADOR';

SET SQL_SAFE_UPDATES = 1;

INSERT INTO cidade (nome) VALUES ('Marabá');


INSERT INTO campus (nome) VALUES
                              ('Campus 1'),
                              ('Campus 2'),
                              ('Campus 3');

INSERT INTO curso (nome, campus_id) VALUES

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


                                        ('Engenharia Civil', 2),
                                        ('Engenharia da Computação', 2),
                                        ('Engenharia de Materiais', 2),
                                        ('Engenharia de Minas e Meio Ambiente', 2),
                                        ('Engenharia Elétrica', 2),
                                        ('Engenharia Mecânica', 2),
                                        ('Engenharia Química', 2),
                                        ('Geologia', 2),
                                        ('Sistemas de Informação', 2),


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





