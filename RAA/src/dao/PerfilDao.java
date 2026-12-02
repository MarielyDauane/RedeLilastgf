package dao;

import model.Perfil;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class PerfilDao {

    public Perfil buscarPorAluno(int idPessoa) {
        String sql = "SELECT id_pessoa, nome_perfil, bio, foto_url, telefone FROM perfil WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPessoa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Perfil p = new Perfil();
                    p.setNomePerfil(rs.getString("nome_perfil"));
                    p.setBio(rs.getString("bio"));
                    p.setFotoCaminho(rs.getString("foto_url"));
                    p.setTelefone(rs.getString("telefone"));
                    return p;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar perfil: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void salvarOuAtualizar(int idPessoa, String nomePerfil, String bio, String fotoCaminho, String telefone) {
        String sqlUpdate = "UPDATE perfil SET nome_perfil = ?, bio = ?, foto_url = ?, telefone = ? WHERE id_pessoa = ?";
        String sqlInsert = "INSERT INTO perfil (id_pessoa, nome_perfil, bio, foto_url, telefone) VALUES (?, ?, ?, ?, ?)";

        // Garante nome_perfil preenchido (NOT NULL UNIQUE) e telefone nulo se estiver vazio (para não violar UNIQUE)
        String arrobaFinal = (nomePerfil == null || nomePerfil.isBlank()) ? "@usuaria_" + idPessoa : nomePerfil.trim();
        String telFinal = (telefone == null || telefone.isBlank()) ? null : telefone.trim();
        String fotoFinal = (fotoCaminho == null || fotoCaminho.isBlank()) ? null : fotoCaminho.trim();

        try (Connection conn = Conexao.getConnection()) {
            try (PreparedStatement stmtUp = conn.prepareStatement(sqlUpdate)) {
                stmtUp.setString(1, arrobaFinal);
                stmtUp.setString(2, bio);
                if (fotoFinal != null) stmtUp.setString(3, fotoFinal);
                else stmtUp.setNull(3, Types.VARCHAR);
                if (telFinal != null) stmtUp.setString(4, telFinal);
                else stmtUp.setNull(4, Types.VARCHAR);
                stmtUp.setInt(5, idPessoa);

                int linhas = stmtUp.executeUpdate();
                if (linhas == 0) {
                    try (PreparedStatement stmtIn = conn.prepareStatement(sqlInsert)) {
                        stmtIn.setInt(1, idPessoa);
                        stmtIn.setString(2, arrobaFinal);
                        stmtIn.setString(3, bio);
                        if (fotoFinal != null) stmtIn.setString(4, fotoFinal);
                        else stmtIn.setNull(4, Types.VARCHAR);
                        if (telFinal != null) stmtIn.setString(5, telFinal);
                        else stmtIn.setNull(5, Types.VARCHAR);
                        stmtIn.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar perfil: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Falha ao salvar perfil no banco: " + e.getMessage(), e);
        }
    }
}