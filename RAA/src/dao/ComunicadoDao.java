package dao;

import model.Comunicado;
import model.Usuario;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComunicadoDao {

    public boolean publicarComunicado(Comunicado comunicado) {
        String sql = "INSERT INTO comunicado (pessoa_id, titulo, conteudo) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, comunicado.getAutor().getIdPessoa());
            statement.setString(2, comunicado.getTitulo());
            statement.setString(3, comunicado.getConteudo());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao publicar comunicado: " + e.getMessage());
        }
        return false;
    }

    public List<Comunicado> listarPorAutor(int idPessoa) {
        String sql = "SELECT c.id, c.titulo, c.conteudo, c.data_publicacao, c.pessoa_id, p.nome, u.tipo " +
                "FROM comunicado c INNER JOIN pessoa p ON p.id_pessoa = c.id_pessoa " +
                "INNER JOIN usuario u ON u.id_pessoa = c.id_pessoa " +
                "WHERE c.id_pessoa = ? ORDER BY c.data_publicacao DESC";

        List<Comunicado> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idPessoa);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarComunicado(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar comunicados: " + e.getMessage());
        }
        return lista;
    }

    public List<Comunicado> listarTodos() {
        String sql = "SELECT c.id, c.titulo, c.conteudo, c.data_publicacao, c.id_pessoa, p.nome, u.tipo " +
                "FROM comunicado c INNER JOIN pessoa p ON p.id_pessoa = c.id_pessoa " +
                "INNER JOIN usuario u ON u.id_pessoa = c.id_pessoa" +
                "ORDER BY c.data_publicacao DESC";

        List<Comunicado> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarComunicado(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar comunicados: " + e.getMessage());
        }
        return lista;
    }

    public int buscarIdAutor(int idComunicado) {
        String sql = "SELECT pessoa_id FROM comunicado WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idComunicado);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("pessoa_id");
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        return 0;
    }

    public boolean excluirComunicado(int idComunicado) {
        String sql = "DELETE FROM comunicado WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idComunicado);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao excluir comunicado: " + e.getMessage());
        }
        return false;
    }

    private Comunicado montarComunicado(ResultSet rs) throws SQLException {
        Comunicado comunicado = new Comunicado();
        comunicado.setId(rs.getInt("id"));
        comunicado.setTitulo(rs.getString("titulo"));
        comunicado.setConteudo(rs.getString("conteudo"));
        comunicado.setDataPublicacao(rs.getTimestamp("data_publicacao").toLocalDateTime());

        Usuario autor = new Usuario();
        autor.setIdPessoa(rs.getInt("pessoa_id"));
        autor.setNome(rs.getString("nome"));
        autor.setTipo(rs.getString("tipo"));
        comunicado.setAutor(autor);

        return comunicado;
    }
}