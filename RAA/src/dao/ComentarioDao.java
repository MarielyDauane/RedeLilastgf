package dao;

import model.Comentario;
import model.Aluno;
import util.Conexao;
import util.ErroBancoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComentarioDao {

    public void adicionarComentario(Comentario comentario) {
        String sql = "INSERT INTO comentario (texto, anonimo, autor_id, relato_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, comentario.getTexto());
            statement.setBoolean(2, comentario.isAnonimo());
            statement.setInt(3, comentario.getAutor().getIdPessoa());
            statement.setInt(4, comentario.getRelato().getIdRelato());
            statement.executeUpdate();   // data_criacao é preenchida pelo próprio banco

            System.out.println("Comentário adicionado com sucesso!");
        } catch (SQLException e) {
            // Antes o erro só ia para o console e o comentário "sumia" sem avisar
            throw new ErroBancoException("Não foi possível salvar o comentário: " + e.getMessage(), e);
        }
    }

    public List<Comentario> mostrarComentario(int idRelato) {
        List<Comentario> comentarios = new ArrayList<>();

        String sql = "SELECT c.id_comentario, c.texto, c.anonimo, c.data_criacao, c.autor_id, p.nome AS nome_autor " +
                "FROM comentario c " +
                "INNER JOIN pessoa p ON c.autor_id = p.id_pessoa " +
                "WHERE c.relato_id = ? ORDER BY c.data_criacao DESC";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idRelato);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Comentario coment = new Comentario();
                    coment.setIdComentario(resultSet.getInt("id_comentario"));
                    coment.setTexto(resultSet.getString("texto"));
                    coment.setAnonimo(resultSet.getBoolean("anonimo"));
                    coment.setData(resultSet.getTimestamp("data_criacao").toLocalDateTime().toLocalDate());

                    Aluno autor = new Aluno();
                    autor.setIdPessoa(resultSet.getInt("autor_id"));
                    autor.setNome(resultSet.getString("nome_autor"));
                    coment.setAutor(autor);

                    comentarios.add(coment);
                }
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Não foi possível carregar os comentários: " + e.getMessage(), e);
        }
        return comentarios;
    }

    public void atualizarComentario(Comentario comentario) {
        String sql = "UPDATE comentario SET texto = ?, anonimo = ? WHERE id_comentario = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, comentario.getTexto());
            statement.setBoolean(2, comentario.isAnonimo());
            statement.setInt(3, comentario.getIdComentario());
            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Comentário atualizado!");
            } else {
                System.out.println("Comentário não encontrado.");
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void deletarComentario(int idComentario) {
        String sql = "DELETE FROM comentario WHERE id_comentario = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idComentario);
            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Comentário removido com sucesso!");
            } else {
                System.out.println("Comentário não encontrado.");
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}