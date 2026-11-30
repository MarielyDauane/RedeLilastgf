package dao;

import model.Relato;
import model.Aluno;
import model.CategoriaRelato;
import model.StatusRelato;
import util.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RelatoDao {

    public void criarRelato(Relato relato) {
        String sql = "INSERT INTO relato (titulo, descricao, local, data, usuario_anonimo, categoria, status, autor_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, relato.getTitulo());
            statement.setString(2, relato.getDescricao());
            statement.setString(3, relato.getLocal());
            statement.setDate(4, java.sql.Date.valueOf(relato.getData()));
            statement.setBoolean(5, relato.isUsuarioAnonimo());
            statement.setString(6, relato.getCategoria().name());
            statement.setString(7, relato.getStatus().name());
            statement.setInt(8, relato.getAutor().getIdPessoa());
            statement.executeUpdate();

            System.out.println("Relato criado com sucesso!");

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public List<Relato> mostrarRelatos() {
        List<Relato> relatos = new ArrayList<>();
        String sql = "SELECT r.*, p.nome AS nome_autor FROM relato r INNER JOIN pessoa p ON r.autor_id = p.id_pessoa";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Relato relato = new Relato();
                relato.setIdRelato(resultSet.getInt("id_relato"));
                relato.setTitulo(resultSet.getString("titulo"));
                relato.setDescricao(resultSet.getString("descricao"));
                relato.setLocal(resultSet.getString("local"));
                relato.setData(resultSet.getDate("data").toLocalDate());
                relato.setUsuarioAnonimo(resultSet.getBoolean("usuario_anonimo"));
                relato.setCategoria(CategoriaRelato.valueOf(resultSet.getString("categoria")));
                relato.setStatus(StatusRelato.valueOf(resultSet.getString("status")));

                Aluno autor = new Aluno();
                autor.setIdPessoa(resultSet.getInt("autor_id"));
                autor.setNome(resultSet.getString("nome_autor"));
                relato.setAutor(autor);

                relatos.add(relato);
            }
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        return relatos;
    }

    public void atualizarRelato(Relato relato) {
        String sql = "UPDATE relato SET titulo = ?, descricao = ?, local = ?, data = ?, usuario_anonimo = ?, categoria = ?, status = ? WHERE id_relato = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, relato.getTitulo());
            statement.setString(2, relato.getDescricao());
            statement.setString(3, relato.getLocal());
            statement.setDate(4, java.sql.Date.valueOf(relato.getData()));
            statement.setBoolean(5, relato.isUsuarioAnonimo());
            statement.setString(6, relato.getCategoria().name());
            statement.setString(7, relato.getStatus().name());
            statement.setInt(8, relato.getIdRelato());

            int linhasAfetadas = statement.executeUpdate();
            if (linhasAfetadas > 0) {
                System.out.println("Relato atualizado com sucesso!");
            } else {
                System.out.println("Relato não encontrado.");
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void deletarRelato(int idRelato) {
        String sql = "DELETE FROM relato WHERE id_relato = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idRelato);
            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Relato removido com sucesso!");
            } else {
                System.out.println("Relato não encontrado.");
            }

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

            int linhasAfetadas = statement.executeUpdate();
            if (linhasAfetadas > 0) {
                System.out.println("Status do relato #" + idRelato + " atualizado para: " + novoStatus);
            } else {
                System.out.println("Relato #" + idRelato + " não encontrado para atualização.");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar status do relato: " + e.getMessage());
        }
    }

    public List<Relato> listarRelatosDoAluno(int idAutor) {
        List<Relato> relatos = new ArrayList<>();
        String sql = "SELECT * FROM relato WHERE autor_id = ? ORDER BY data DESC";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAutor);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Relato relato = new Relato();
                relato.setIdRelato(rs.getInt("id_relato"));
                relato.setTitulo(rs.getString("titulo"));
                relato.setDescricao(rs.getString("descricao"));
                relato.setLocal(rs.getString("local"));
                relato.setData(rs.getDate("data").toLocalDate());
                relato.setCategoria(CategoriaRelato.valueOf(rs.getString("categoria")));
                relato.setStatus(StatusRelato.valueOf(rs.getString("status")));
                relatos.add(relato);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return relatos;
    }
}