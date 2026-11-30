package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Perfil;
import util.Conexao;
public class PerfilDao {

    public boolean inserir(Perfil perfil) {
        String sql = "INSERT INTO perfil (id_pessoa, nome_perfil, bio, foto_caminho, telefone) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, perfil.getIdPessoa());
            stmt.setString(2, perfil.getNomePerfil());
            stmt.setString(3, perfil.getBio());
            stmt.setString(4, perfil.getFotoCaminho());
            stmt.setString(5, perfil.getTelefone());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao inserir perfil: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizar(Perfil perfil) {
        String sql = "UPDATE perfil SET nome_perfil = ?, bio = ?, foto_caminho = ?, telefone = ? WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, perfil.getNomePerfil());
            stmt.setString(2, perfil.getBio());
            stmt.setString(3, perfil.getFotoCaminho());
            stmt.setString(4, perfil.getTelefone());
            stmt.setInt(5, perfil.getIdPessoa());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar perfil: " + e.getMessage());
            return false;
        }
    }

    public Perfil buscarPorIdPessoa(int idPessoa) {
        String sql = "SELECT * FROM perfil WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPessoa);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Perfil perfil = new Perfil();
                    perfil.setIdPessoa(rs.getInt("id_pessoa"));
                    perfil.setNomePerfil(rs.getString("nome_perfil"));
                    perfil.setBio(rs.getString("bio"));
                    perfil.setFotoCaminho(rs.getString("foto_caminho"));
                    perfil.setTelefone(rs.getString("telefone"));
                    return perfil;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar perfil: " + e.getMessage());
        }
        return null;
    }
}