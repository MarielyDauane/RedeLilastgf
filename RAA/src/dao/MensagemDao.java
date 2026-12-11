package dao;

import model.Mensagem;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MensagemDao {
    private static final String BASE =
            "SELECT m.id, m.autor_id, p.nome, m.texto, m.data_envio, m.imagem "
            + "FROM mensagem m JOIN pessoa p ON p.id_pessoa = m.autor_id "
            + "WHERE m.comunidade_id = ? "
            + "AND EXISTS (SELECT 1 FROM participacao pa "
            + "            WHERE pa.comunidade_id = m.comunidade_id AND pa.usuario_id = ?) ";

    public List<Mensagem> ultimas(int idComunidade, int idPessoa, int limite) throws SQLException {
        List<Mensagem> lista = consultar(BASE + "ORDER BY m.id DESC LIMIT ?",
                idComunidade, idPessoa, limite);
        Collections.reverse(lista);
        return lista;
    }

    public List<Mensagem> apos(int idComunidade, int idPessoa, int ultimoId) throws SQLException {
        return consultar(BASE + "AND m.id > ? ORDER BY m.id ASC LIMIT 200",
                idComunidade, idPessoa, ultimoId);
    }

    public boolean inserir(int idComunidade, int idPessoa, String texto, byte[] imagem) throws SQLException {
        String sql = "INSERT INTO mensagem (comunidade_id, autor_id, texto, imagem) "
                + "SELECT ?, ?, ?, ? FROM participacao WHERE comunidade_id = ? AND usuario_id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM usuario WHERE id_pessoa = ? AND tipo = 'GESTOR_INSTITUCIONAL')";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idComunidade);
            ps.setInt(2, idPessoa);
            ps.setString(3, texto);
            if (imagem == null) {
                ps.setNull(4, Types.BLOB);
            } else {
                ps.setBytes(4, imagem);
            }
            ps.setInt(5, idComunidade);
            ps.setInt(6, idPessoa);
            ps.setInt(7, idPessoa);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Mensagem> consultar(String sql, Object... params) throws SQLException {
        List<Mensagem> lista = new ArrayList<>();
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Mensagem(rs.getInt("id"), rs.getInt("autor_id"),
                            rs.getString("nome"), rs.getString("texto"),
                            rs.getTimestamp("data_envio").toLocalDateTime(), rs.getBytes("imagem")));
                }
            }
        }
        return lista;
    }
}
