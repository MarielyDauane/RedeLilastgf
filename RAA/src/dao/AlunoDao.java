package dao;

import model.Aluno;
import model.Cidade;
import model.Curso;
import util.Conexao;

import javax.swing.JOptionPane;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlunoDao {

    public void inserir(Aluno aluno) {
        String sqlPessoa = "INSERT INTO pessoa (nome) VALUES (?)";
        String sqlUsuario = "INSERT INTO usuario (pessoa_id, email, senha, tipo, status) VALUES (?, ?, ?, 'ALUNA', 'PENDENTE')";
        String sqlAluno = "INSERT INTO aluno (usuario_id, data_nascimento, cidade_id, curso_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS)) {
                stmtPessoa.setString(1, aluno.getNome());
                stmtPessoa.executeUpdate();

                ResultSet rs = stmtPessoa.getGeneratedKeys();
                if (rs.next()) {
                    int idPessoa = rs.getInt(1);
                    aluno.setIdPessoa(idPessoa);

                    try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                        stmtUser.setInt(1, idPessoa);
                        stmtUser.setString(2, aluno.getEmail());
                        stmtUser.setString(3, aluno.getSenha());
                        stmtUser.executeUpdate();
                    }

                    try (PreparedStatement stmtAluno = conn.prepareStatement(sqlAluno)) {
                        stmtAluno.setInt(1, idPessoa);
                        stmtAluno.setDate(2, Date.valueOf(aluno.getDataNascimento()));
                        stmtAluno.setInt(3, aluno.getCidade().getIdCidade());
                        stmtAluno.setInt(4, aluno.getCurso().getIdCurso());
                        stmtAluno.executeUpdate();
                    }
                }

                conn.commit();
                JOptionPane.showMessageDialog(null, "Aluna cadastrada com sucesso!");

            } catch (SQLIntegrityConstraintViolationException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(null, "Já existe um usuário cadastrado com este e-mail (ou dados de Cidade/Curso inválidos).");
            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(null, "Erro ao cadastrar aluna: " + e.getMessage());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro de conexão com o banco: " + e.getMessage());
        }
    }

    public void deletar(int idPessoa) {
        String sqlAluno = "DELETE FROM aluno WHERE usuario_id = ?";
        String sqlUsuario = "DELETE FROM usuario WHERE pessoa_id = ?";
        String sqlPessoa = "DELETE FROM pessoa WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtAluno = conn.prepareStatement(sqlAluno);
                 PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa)) {

                stmtAluno.setInt(1, idPessoa);
                stmtAluno.executeUpdate();

                stmtUser.setInt(1, idPessoa);
                stmtUser.executeUpdate();

                stmtPessoa.setInt(1, idPessoa);
                int linhasAfetadas = stmtPessoa.executeUpdate();

                if (linhasAfetadas > 0) {
                    JOptionPane.showMessageDialog(null, "Aluna excluída com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhuma aluna encontrada com esse ID.");
                }
                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(null, "Erro ao excluir aluna: " + e.getMessage());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro de conexão com o banco: " + e.getMessage());
        }
    }

    public void atualizar(Aluno aluno) {
        String sqlPessoa = "UPDATE pessoa SET nome = ? WHERE id_pessoa = ?";
        String sqlUsuario = "UPDATE usuario SET email = ?, senha = ? WHERE pessoa_id = ?";
        String sqlAluno = "UPDATE aluno SET data_nascimento = ?, cidade_id = ?, curso_id = ? WHERE usuario_id = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa);
                 PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtAluno = conn.prepareStatement(sqlAluno)) {

                stmtPessoa.setString(1, aluno.getNome());
                stmtPessoa.setInt(2, aluno.getIdPessoa());
                stmtPessoa.executeUpdate();

                stmtUser.setString(1, aluno.getEmail());
                stmtUser.setString(2, aluno.getSenha());
                stmtUser.setInt(3, aluno.getIdPessoa());
                stmtUser.executeUpdate();

                stmtAluno.setDate(1, Date.valueOf(aluno.getDataNascimento()));
                stmtAluno.setInt(2, aluno.getCidade().getIdCidade());
                stmtAluno.setInt(3, aluno.getCurso().getIdCurso());
                stmtAluno.setInt(4, aluno.getIdPessoa());
                int linhasAfetadas = stmtAluno.executeUpdate();

                if (linhasAfetadas > 0) {
                    JOptionPane.showMessageDialog(null, "Dados atualizados com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhuma aluna encontrada para atualizar.");
                }
                conn.commit();

            } catch (SQLIntegrityConstraintViolationException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(null, "Conflito de dados ao atualizar (e-mail duplicado, etc).");
            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(null, "Erro ao atualizar: " + e.getMessage());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro de conexão com o banco: " + e.getMessage());
        }
    }

    public List<Aluno> listarTodos() {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT p.id_pessoa, p.nome, u.email, u.senha, a.data_nascimento, " +
                "c.id_cidade, c.nome AS nome_cidade, cu.id_curso, cu.nome AS nome_curso " +
                "FROM aluno a " +
                "JOIN usuario u ON a.usuario_id = u.pessoa_id " +
                "JOIN pessoa p ON u.pessoa_id = p.id_pessoa " +
                "JOIN cidade c ON a.cidade_id = c.id_cidade " +
                "JOIN curso cu ON a.curso_id = cu.id_curso";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Aluno aluno = new Aluno();
                aluno.setIdPessoa(rs.getInt("id_pessoa"));
                aluno.setNome(rs.getString("nome"));
                aluno.setEmail(rs.getString("email"));
                aluno.setSenha(rs.getString("senha"));
                aluno.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());

                Cidade cidade = new Cidade(rs.getInt("id_cidade"), rs.getString("nome_cidade"));
                Curso curso = new Curso(rs.getInt("id_curso"), rs.getString("nome_curso"));

                aluno.setCidade(cidade);
                aluno.setCurso(curso);

                alunos.add(aluno);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar alunas: " + e.getMessage());
        }
        return alunos;
    }

    public Aluno buscarPorUsuarioId(int usuarioId) {
        String sql = "SELECT * FROM aluno WHERE usuario_id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Aluno aluno = new Aluno();
                aluno.setIdPessoa(rs.getInt("usuario_id"));
                return aluno;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}