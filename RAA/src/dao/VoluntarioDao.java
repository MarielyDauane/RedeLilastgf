
package dao;

import model.Voluntario;
import model.TipoUsuario;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VoluntarioDao {

    public boolean cadastrarVoluntario(Voluntario voluntario) {
        voluntario.setTipo(TipoUsuario.VOLUNTARIO.name());

        String sqlPessoa = "INSERT INTO pessoa (nome) VALUES (?)";
        String sqlUsuario = "INSERT INTO usuario (id_pessoa, email, tipo, senha, status) VALUES (?, ?, ?, ?, 'PENDENTE')";
        String sqlVoluntario = "INSERT INTO voluntario (usuario_id, contato) VALUES (?, ?)";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtVoluntario = conn.prepareStatement(sqlVoluntario)) {

                stmtPessoa.setString(1, voluntario.getNome());
                stmtPessoa.executeUpdate();

                int idPessoa;

                try (ResultSet generatedKeys = stmtPessoa.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        conn.rollback();
                        return false;
                    }
                    idPessoa = generatedKeys.getInt(1);
                }

                voluntario.setIdPessoa(idPessoa);

                stmtUsuario.setInt(1, idPessoa);
                stmtUsuario.setString(2, voluntario.getEmail());
                stmtUsuario.setString(3, voluntario.getTipo());
                stmtUsuario.setString(4, voluntario.getSenha());
                stmtUsuario.executeUpdate();

                stmtVoluntario.setInt(1, idPessoa);
                stmtVoluntario.setString(2, voluntario.getContato());
                stmtVoluntario.executeUpdate();

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro ao cadastrar voluntário: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Erro na conexão: " + e.getMessage());
            return false;
        }
    }

    public Voluntario mostrarInfos(int idPessoa) {
        String sql = "SELECT p.id_pessoa, p.nome, u.email, v.contato, v.biografia " +
                "FROM pessoa p " +
                "INNER JOIN usuario u ON p.id_pessoa = u.id_pessoa " +
                "INNER JOIN voluntario v ON u.id_pessoa = v.usuario_id " +
                "WHERE p.id_pessoa = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idPessoa);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    Voluntario voluntario = new Voluntario();
                    voluntario.setIdPessoa(rs.getInt("id_pessoa"));
                    voluntario.setNome(rs.getString("nome"));
                    voluntario.setEmail(rs.getString("email"));
                    voluntario.setContato(rs.getString("contato"));
                    voluntario.setBiografia(rs.getString("biografia"));
                    return voluntario;
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar voluntário: " + e.getMessage());
        }

        return null;
    }

    public List<Voluntario> listarVoluntarios() {
        String sql = "SELECT p.id_pessoa, p.nome, u.email, v.contato, v.biografia " +
                "FROM pessoa p " +
                "INNER JOIN usuario u ON p.id_pessoa = u.id_pessoa " +
                "INNER JOIN voluntario v ON u.id_pessoa = v.usuario_id " +
                "WHERE u.status = 'APROVADO' " +
                "ORDER BY p.nome";

        List<Voluntario> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                Voluntario voluntario = new Voluntario();
                voluntario.setIdPessoa(rs.getInt("id_pessoa"));
                voluntario.setNome(rs.getString("nome"));
                voluntario.setEmail(rs.getString("email"));
                voluntario.setContato(rs.getString("contato"));
                voluntario.setBiografia(rs.getString("biografia"));
                lista.add(voluntario);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar voluntários: " + e.getMessage());
        }

        return lista;
    }

    public boolean atualizarVoluntario(Voluntario voluntario) {
        String sqlPessoa = "UPDATE pessoa SET nome = ? WHERE id_pessoa = ?";
        String sqlUsuario = "UPDATE usuario SET email = ? WHERE id_pessoa = ?";
        String sqlVoluntario = "UPDATE voluntario SET contato = ?, biografia = ? WHERE usuario_id = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtVoluntario = conn.prepareStatement(sqlVoluntario)) {

                stmtPessoa.setString(1, voluntario.getNome());
                stmtPessoa.setInt(2, voluntario.getIdPessoa());
                stmtPessoa.executeUpdate();

                stmtUsuario.setString(1, voluntario.getEmail());
                stmtUsuario.setInt(2, voluntario.getIdPessoa());
                stmtUsuario.executeUpdate();

                stmtVoluntario.setString(1, voluntario.getContato());
                stmtVoluntario.setString(2, voluntario.getBiografia());
                stmtVoluntario.setInt(3, voluntario.getIdPessoa());
                stmtVoluntario.executeUpdate();

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro ao atualizar voluntário: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Erro na conexão: " + e.getMessage());
            return false;
        }
    }

    public boolean deletarVoluntario(int idPessoa) {
        String sqlComunicados = "DELETE FROM comunicado WHERE pessoa_id = ?";
        String sqlVoluntario = "DELETE FROM voluntario WHERE usuario_id = ?";
        String sqlUsuario = "DELETE FROM usuario WHERE id_pessoa = ?";
        String sqlPessoa = "DELETE FROM pessoa WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtComunicados = conn.prepareStatement(sqlComunicados);
                 PreparedStatement stmtVoluntario = conn.prepareStatement(sqlVoluntario);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario);
                 PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa)) {

                stmtComunicados.setInt(1, idPessoa);
                stmtComunicados.executeUpdate();

                stmtVoluntario.setInt(1, idPessoa);
                stmtVoluntario.executeUpdate();

                stmtUsuario.setInt(1, idPessoa);
                stmtUsuario.executeUpdate();

                stmtPessoa.setInt(1, idPessoa);
                int linhasAfetadas = stmtPessoa.executeUpdate();

                if (linhasAfetadas > 0) {
                    conn.commit();
                    return true;
                }

                conn.rollback();
                return false;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro ao excluir voluntário: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Erro na conexão: " + e.getMessage());
            return false;
        }
    }
}
