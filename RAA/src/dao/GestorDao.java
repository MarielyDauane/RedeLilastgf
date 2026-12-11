package dao;

import model.Cidade;
import model.GestorInstitucional;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
public class GestorDao {

    public void cadastrarGestor(GestorInstitucional gestor) {
        gestor.setTipo(GestorInstitucional.TIPO);

        String sqlPessoa = "INSERT INTO pessoa (nome) VALUES (?)";
        String sqlUsuario = "INSERT INTO usuario (id_pessoa, email, tipo, senha, status) VALUES (?, ?, ?, ?, 'PENDENTE')";
        String sqlGestor = "INSERT INTO gestor_institucional (usuario_id, telefone, cargo, cidade_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtGestor = conn.prepareStatement(sqlGestor)) {

                stmtPessoa.setString(1, gestor.getNome());
                stmtPessoa.executeUpdate();

                int idPessoaGerado = 0;
                try (ResultSet generatedKeys = stmtPessoa.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        idPessoaGerado = generatedKeys.getInt(1);
                        gestor.setIdPessoa(idPessoaGerado);
                    }
                }

                if (idPessoaGerado > 0) {
                    stmtUsuario.setInt(1, idPessoaGerado);
                    stmtUsuario.setString(2, gestor.getEmail());
                    stmtUsuario.setString(3, gestor.getTipo());
                    stmtUsuario.setString(4, gestor.getSenha());
                    stmtUsuario.executeUpdate();

                    stmtGestor.setInt(1, idPessoaGerado);
                    stmtGestor.setString(2, gestor.getTelefone());
                    stmtGestor.setString(3, gestor.getCargo());
                    stmtGestor.setInt(4, gestor.getCidade().getIdCidade());
                    stmtGestor.executeUpdate();

                    conn.commit();
                    System.out.println("Gestor cadastrado com sucesso!");
                } else {
                    conn.rollback();
                    System.out.println("Não foi possível obter o ID da pessoa.");
                }

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro no processo de inserção: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Erro na conexão: " + e.getMessage());
        }
    }

    public GestorInstitucional mostrarInfos(int idPessoa) {
        String sql = "SELECT p.id_pessoa, p.nome, u.email, g.id AS id_gestor, g.telefone, g.cargo, " +
                "ci.id_cidade, ci.nome AS nome_cidade " +
                "FROM pessoa p " +
                "INNER JOIN usuario u ON p.id_pessoa = u.id_pessoa " +
                "INNER JOIN gestor_institucional g ON u.id_pessoa = g.usuario_id " +
                "LEFT JOIN cidade ci ON g.cidade_id = ci.id_cidade " +
                "WHERE p.id_pessoa = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idPessoa);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    GestorInstitucional gestor = new GestorInstitucional();
                    gestor.setIdPessoa(resultSet.getInt("id_pessoa"));
                    gestor.setNome(resultSet.getString("nome"));
                    gestor.setEmail(resultSet.getString("email"));
                    gestor.setIdGestor(resultSet.getInt("id_gestor"));
                    gestor.setTelefone(resultSet.getString("telefone"));
                    gestor.setCargo(resultSet.getString("cargo"));

                    if (resultSet.getInt("id_cidade") > 0) {
                        gestor.setCidade(new Cidade(resultSet.getInt("id_cidade"), resultSet.getString("nome_cidade")));
                    }
                    return gestor;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        return null;
    }

    public void atualizarGestor(GestorInstitucional gestor) {
        String sqlPessoa = "UPDATE pessoa SET nome = ? WHERE id_pessoa = ?";
        String sqlUsuario = "UPDATE usuario SET email = ? WHERE id_pessoa = ?";
        String sqlGestor = "UPDATE gestor_institucional SET telefone = ?, cargo = ?, cidade_id = ? WHERE usuario_id = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtGestor = conn.prepareStatement(sqlGestor)) {

                stmtPessoa.setString(1, gestor.getNome());
                stmtPessoa.setInt(2, gestor.getIdPessoa());
                stmtPessoa.executeUpdate();

                stmtUsuario.setString(1, gestor.getEmail());
                stmtUsuario.setInt(2, gestor.getIdPessoa());
                int linhasUsuario = stmtUsuario.executeUpdate();

                stmtGestor.setString(1, gestor.getTelefone());
                stmtGestor.setString(2, gestor.getCargo());
                stmtGestor.setInt(3, gestor.getCidade().getIdCidade());
                stmtGestor.setInt(4, gestor.getIdPessoa());
                int linhasGestor = stmtGestor.executeUpdate();

                if (linhasUsuario > 0 && linhasGestor > 0) {
                    conn.commit();
                    System.out.println("Dados atualizados com sucesso!");
                } else {
                    conn.rollback();
                    System.out.println("Gestor não encontrado.");
                }
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void deletarGestor(int idPessoa) {
        String sqlGestor = "DELETE FROM gestor_institucional WHERE usuario_id = ?";
        String sqlUsuario = "DELETE FROM usuario WHERE id_pessoa = ?";
        String sqlPessoa = "DELETE FROM pessoa WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtGestor = conn.prepareStatement(sqlGestor);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa)) {

                stmtGestor.setInt(1, idPessoa);
                stmtGestor.executeUpdate();

                stmtUsuario.setInt(1, idPessoa);
                stmtUsuario.executeUpdate();

                stmtPessoa.setInt(1, idPessoa);
                int linhasAfetadas = stmtPessoa.executeUpdate();

                if (linhasAfetadas > 0) {
                    conn.commit();
                    System.out.println("Gestor removido!");
                } else {
                    conn.rollback();
                    System.out.println("Gestor não encontrado.");
                }
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Não foi possível remover o gestor: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
