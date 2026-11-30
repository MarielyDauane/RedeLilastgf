package dao;

import model.Cidade;
import util.Conexao;

import javax.swing.JOptionPane;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CidadeDao {

    public void inserir(Cidade cidade) {
        String sql = "INSERT INTO cidade (nome) VALUES (?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, cidade.getNome());
            statement.executeUpdate();

            JOptionPane.showMessageDialog(null, "Cidade cadastrada com sucesso!");

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "Já existe uma cidade cadastrada com este nome.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao cadastrar cidade: " + e.getMessage());
        }
    }

    public void deletar(int idCidade) {
        String sql = "DELETE FROM cidade WHERE id_cidade = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idCidade);
            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas > 0) {
                JOptionPane.showMessageDialog(null, "Cidade excluída com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhuma cidade encontrada com esse ID.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "Não é possível excluir esta cidade pois existem alunas vinculadas a ela.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao excluir cidade: " + e.getMessage());
        }
    }

    public void atualizar(Cidade cidade) {
        String sql = "UPDATE cidade SET nome = ? WHERE id_cidade = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, cidade.getNome());
            statement.setInt(2, cidade.getIdCidade());

            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas > 0) {
                JOptionPane.showMessageDialog(null, "Cidade atualizada com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhuma cidade encontrada para atualizar.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "Já existe outra cidade com este nome.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar cidade: " + e.getMessage());
        }
    }

    public List<Cidade> listarTodas() {
        List<Cidade> cidades = new ArrayList<>();
        String sql = "SELECT id_cidade, nome FROM cidade ORDER BY nome";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cidade cidade = new Cidade();
                cidade.setIdCidade(rs.getInt("id_cidade"));
                cidade.setNome(rs.getString("nome"));
                cidades.add(cidade);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar cidades: " + e.getMessage());
        }

        return cidades;
    }
}