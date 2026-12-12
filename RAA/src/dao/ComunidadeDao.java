package dao;

import model.Comunidade;
import model.StatusComunidade;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ComunidadeDao {
    private static final String BASE =
            "SELECT c.id, c.nome, c.descricao, c.status, c.data_criacao, c.criador_id, c.foto, "
            + "p.nome AS criador, "
            + "(SELECT COUNT(*) FROM participacao x WHERE x.comunidade_id = c.id) AS total, "
            + "EXISTS (SELECT 1 FROM participacao y WHERE y.comunidade_id = c.id "
            + "        AND y.usuario_id = ?) AS participa "
            + "FROM comunidade c JOIN pessoa p ON p.id_pessoa = c.criador_id ";

    public boolean inserir(int idPessoa, String nome, String descricao, byte[] foto) throws SQLException {
        String sql = "INSERT INTO comunidade (criador_id, nome, descricao, foto) "
                + "SELECT ?, ?, ?, ? FROM usuario WHERE id_pessoa = ? AND tipo <> 'GESTOR_INSTITUCIONAL'";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPessoa);
            ps.setString(2, nome);
            ps.setString(3, descricao);
            if (foto == null) {
                ps.setNull(4, Types.BLOB);
            } else {
                ps.setBytes(4, foto);
            }
            ps.setInt(5, idPessoa);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean atualizarFoto(int idComunidade, int idPessoa, byte[] foto) throws SQLException {
        String sql = "UPDATE comunidade SET foto = ? WHERE id = ? AND criador_id = ?";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBytes(1, foto);
            ps.setInt(2, idComunidade);
            ps.setInt(3, idPessoa);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Comunidade> listarAprovadas(int idPessoa) throws SQLException {
        return consultar(BASE + "WHERE c.status = 'APROVADO' ORDER BY c.nome", idPessoa);
    }

    public List<Comunidade> listarDaPessoa(int idPessoa) throws SQLException {
        return consultar(BASE + "WHERE c.status = 'APROVADO' AND EXISTS ("
                + "SELECT 1 FROM participacao z WHERE z.comunidade_id = c.id AND z.usuario_id = ?) "
                + "ORDER BY c.nome", idPessoa, idPessoa);
    }

    public List<Comunidade> listarSolicitacoes(int idPessoa) throws SQLException {
        return consultar(BASE + "WHERE c.criador_id = ? ORDER BY c.data_criacao DESC", idPessoa, idPessoa);
    }

    public List<Comunidade> listarPendentes() throws SQLException {
        return consultar(BASE + "WHERE c.status = 'PENDENTE' ORDER BY c.data_criacao", 0);
    }

    public boolean atualizarStatus(int idComunidade, StatusComunidade novo) throws SQLException {
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                int alteradas;
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE comunidade SET status = ? WHERE id = ? AND status = 'PENDENTE'")) {
                    ps.setString(1, novo.name());
                    ps.setInt(2, idComunidade);
                    alteradas = ps.executeUpdate();
                }
                if (alteradas > 0 && novo == StatusComunidade.APROVADO) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT IGNORE INTO participacao (comunidade_id, usuario_id) "
                            + "SELECT id, criador_id FROM comunidade WHERE id = ?")) {
                        ps.setInt(1, idComunidade);
                        ps.executeUpdate();
                    }
                }
                c.commit();
                return alteradas > 0;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public boolean excluir(int idComunidade) throws SQLException {
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM comunidade WHERE id = ?")) {
            ps.setInt(1, idComunidade);
            return ps.executeUpdate() > 0;
        }
    }

    public void entrar(int idComunidade, int idPessoa) throws SQLException {
        String sql = "INSERT IGNORE INTO participacao (comunidade_id, usuario_id) "
                + "SELECT id, ? FROM comunidade WHERE id = ? AND status = 'APROVADO' "
                + "AND NOT EXISTS (SELECT 1 FROM usuario WHERE id_pessoa = ? AND tipo = 'GESTOR_INSTITUCIONAL')";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPessoa);
            ps.setInt(2, idComunidade);
            ps.setInt(3, idPessoa);
            ps.executeUpdate();
        }
    }

    public void sair(int idComunidade, int idPessoa) throws SQLException {
        String sql = "DELETE FROM participacao WHERE comunidade_id = ? AND usuario_id = ? "
                + "AND usuario_id <> (SELECT criador_id FROM comunidade WHERE id = ?)";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idComunidade);
            ps.setInt(2, idPessoa);
            ps.setInt(3, idComunidade);
            ps.executeUpdate();
        }
    }

    private List<Comunidade> consultar(String sql, Object... params) throws SQLException {
        List<Comunidade> lista = new ArrayList<>();
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Comunidade(rs.getInt("id"), rs.getString("nome"),
                            rs.getString("descricao"), StatusComunidade.valueOf(rs.getString("status")),
                            rs.getInt("criador_id"), rs.getString("criador"),
                            rs.getTimestamp("data_criacao").toLocalDateTime(),
                            rs.getInt("total"), rs.getBoolean("participa"), rs.getBytes("foto")));
                }
            }
        }
        return lista;
    }
}
