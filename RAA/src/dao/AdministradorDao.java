package dao;

import model.Administrador;
import model.TipoUsuario;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AdministradorDao {

    public void cadastrarAdmin(Administrador administrador) {
        administrador.setTipo(TipoUsuario.ADMINISTRADOR.name());

        String sqlPessoa = "INSERT INTO pessoa (nome) VALUES (?)";
        String sqlUsuario = "INSERT INTO usuario (pessoa_id, email, tipo, senha, status) VALUES (?, ?, ?, ?, 'APROVADO')";
        String sqlAdmin = "INSERT INTO administrador (usuario_id) VALUES (?)";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtAdmin = conn.prepareStatement(sqlAdmin)) {

                stmtPessoa.setString(1, administrador.getNome());
                stmtPessoa.executeUpdate();

                int idPessoaGerado = 0;
                try (ResultSet generatedKeys = stmtPessoa.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        idPessoaGerado = generatedKeys.getInt(1);
                        administrador.setIdPessoa(idPessoaGerado);
                    }
                }

                if (idPessoaGerado > 0) {
                    stmtUsuario.setInt(1, idPessoaGerado);
                    stmtUsuario.setString(2, administrador.getEmail());
                    stmtUsuario.setString(3, administrador.getTipo());
                    stmtUsuario.setString(4, administrador.getSenha());
                    stmtUsuario.executeUpdate();

                    stmtAdmin.setInt(1, idPessoaGerado);
                    stmtAdmin.executeUpdate();

                    conn.commit();
                    System.out.println("Administrador cadastrado com sucesso!");
                } else {
                    conn.rollback();
                    System.out.println("Não foi possível obter o ID da pessoa.");
                }
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public Administrador consultarAdmin(String nome) {
        String sql = "SELECT p.id_pessoa, p.nome, u.email, u.tipo " +
                "FROM pessoa p " +
                "INNER JOIN usuario u ON p.id_pessoa = u.pessoa_id " +
                "INNER JOIN administrador a ON u.pessoa_id = a.usuario_id " +
                "WHERE p.nome = ?";

        Administrador administrador = null;
        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, nome);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    administrador = new Administrador();
                    administrador.setIdPessoa(resultSet.getInt("id_pessoa"));
                    administrador.setNome(resultSet.getString("nome"));
                    administrador.setEmail(resultSet.getString("email"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        return administrador;
    }

    public void atualizarAdmin(Administrador administrador) {
        String sqlPessoa = "UPDATE pessoa SET nome = ? WHERE id_pessoa = ?";
        String sqlUsuario = "UPDATE usuario SET email = ? WHERE pessoa_id = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario)) {

                stmtPessoa.setString(1, administrador.getNome());
                stmtPessoa.setInt(2, administrador.getIdPessoa());
                stmtPessoa.executeUpdate();

                stmtUsuario.setString(1, administrador.getEmail());
                stmtUsuario.setInt(2, administrador.getIdPessoa());
                int linhasAfetadas = stmtUsuario.executeUpdate();

                if (linhasAfetadas > 0) {
                    conn.commit();
                    System.out.println("Dados atualizados com sucesso!");
                } else {
                    conn.rollback();
                    System.out.println("Administrador não encontrado");
                }
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void deletarAdmin(int idPessoa) {
        String sqlAdmin = "DELETE FROM administrador WHERE usuario_id = ?";
        String sqlUsuario = "DELETE FROM usuario WHERE pessoa_id = ?";
        String sqlPessoa = "DELETE FROM pessoa WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtAdmin = conn.prepareStatement(sqlAdmin);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa)) {

                stmtAdmin.setInt(1, idPessoa);
                stmtAdmin.executeUpdate();

                stmtUsuario.setInt(1, idPessoa);
                stmtUsuario.executeUpdate();

                stmtPessoa.setInt(1, idPessoa);
                int linhasAfetadas = stmtPessoa.executeUpdate();

                if (linhasAfetadas > 0) {
                    conn.commit();
                    System.out.println("Administrador removido!");
                } else {
                    conn.rollback();
                    System.out.println("Administrador não encontrado.");
                }

            } catch (SQLException e) {
                System.out.println("Erro: " + e.getMessage());
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void validarUsuario(String nome, String novoTipo) {
        String sql = "UPDATE usuario u " +
                "INNER JOIN pessoa p ON u.pessoa_id = p.id_pessoa " +
                "SET u.tipo = ? " +
                "WHERE p.nome = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, novoTipo);
            statement.setString(2, nome);
            statement.executeUpdate();

            System.out.println("Usuário validado com sucesso!");

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void analisarRelato(int idRelato, String novoStatus) {
        String sql = "UPDATE relato SET status = ? WHERE id_relato = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, novoStatus);
            statement.setInt(2, idRelato);
            statement.executeUpdate();

            System.out.println("Status do relato atualizado para: " + novoStatus);

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void removerRelato(int idRelato) {
        String sql = "DELETE FROM relato WHERE id_relato = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idRelato);
            statement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}