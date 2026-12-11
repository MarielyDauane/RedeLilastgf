package dao;

import model.CategoriaRelato;
import model.RelatoModeracao;
import model.ResumoAdministracao;
import model.StatusCadastro;
import model.StatusRelato;
import model.UsuarioGestao;
import util.Conexao;
import util.ErroBancoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso a dados do módulo de administração (Almerindo Neto).
 *
 * Regras:
 *  - Toda decisão grava QUEM decidiu e QUANDO (id_admin_* e data_*).
 *  - Os UPDATEs só alteram registros que ainda estão aguardando decisão,
 *    para duas administradoras não moderarem o mesmo item ao mesmo tempo.
 *  - Erros de banco viram ErroBancoException; a tela mostra com Mensagens.erro.
 */
public class AdministradorDao {

    // ------------------------------------------------------------------
    // Autenticação
    // ------------------------------------------------------------------

    /** Confere se o id pertence a uma administradora cadastrada na tabela administrador. */
    public boolean isAdministrador(int idPessoa) {
        String sql = "SELECT 1 FROM administrador WHERE id_pessoa = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPessoa);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao verificar a administradora.", e);
        }
    }

    // ------------------------------------------------------------------
    // Relatos (RFA01, RFA02, RFA06)
    // ------------------------------------------------------------------

    private static final String SELECT_RELATO = """
            SELECT r.id_relato, r.titulo, r.descricao, r.local, r.data_envio,
                   r.usuario_anonimo, r.categoria, r.status, r.autor_id,
                   r.data_moderacao,
                   pa.nome  AS nome_autora,
                   ua.email AS email_autora,
                   pm.nome  AS nome_moderadora
              FROM relato r
              JOIN pessoa  pa ON pa.id_pessoa = r.autor_id
              JOIN usuario ua ON ua.id_pessoa = r.autor_id
              LEFT JOIN pessoa pm ON pm.id_pessoa = r.id_admin_moderador
            """;

    /** Lista relatos com os status informados, do mais recente para o mais antigo. */
    public List<RelatoModeracao> listarRelatos(StatusRelato... status) {
        StringBuilder sql = new StringBuilder(SELECT_RELATO);
        if (status.length > 0) {
            sql.append(" WHERE r.status IN (").append("?,".repeat(status.length - 1)).append("?)");
        }
        sql.append(" ORDER BY r.data_envio DESC");

        List<RelatoModeracao> lista = new ArrayList<>();
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < status.length; i++) {
                ps.setString(i + 1, status[i].name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(lerRelato(rs));
                }
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar relatos.", e);
        }
        return lista;
    }

    /**
     * RFA01 - aprova ou rejeita um relato que ainda aguarda moderação.
     * @return false se o relato já tinha sido moderado (por outra pessoa).
     */
    public boolean moderarRelato(int idRelato, StatusRelato decisao, int idAdministradora) {
        String sql = """
                UPDATE relato
                   SET status = ?, id_admin_moderador = ?, data_moderacao = NOW()
                 WHERE id_relato = ?
                   AND status IN ('PENDENTE', 'EM_ANALISE')
                """;
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, decisao.name());
            ps.setInt(2, idAdministradora);
            ps.setInt(3, idRelato);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao moderar o relato.", e);
        }
    }

    /**
     * RFA02 - exclui um relato já moderado (aprovado ou rejeitado).
     * Os comentários do relato saem junto (ON DELETE CASCADE em comentario).
     */
    public boolean excluirRelato(int idRelato) {
        String sql = "DELETE FROM relato WHERE id_relato = ? AND status IN ('APROVADO', 'REJEITADO')";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idRelato);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao excluir o relato.", e);
        }
    }

    private RelatoModeracao lerRelato(ResultSet rs) throws SQLException {
        RelatoModeracao r = new RelatoModeracao();
        r.setIdRelato(rs.getInt("id_relato"));
        r.setTitulo(rs.getString("titulo"));
        r.setDescricao(rs.getString("descricao"));
        r.setLocal(rs.getString("local"));
        r.setDataEnvio(dataHora(rs.getTimestamp("data_envio")));
        r.setAnonimo(rs.getBoolean("usuario_anonimo"));
        r.setCategoria(CategoriaRelato.valueOf(rs.getString("categoria")));
        r.setStatus(StatusRelato.valueOf(rs.getString("status")));
        r.setIdAutora(rs.getInt("autor_id"));
        r.setNomeAutora(rs.getString("nome_autora"));
        r.setEmailAutora(rs.getString("email_autora"));
        r.setNomeModeradora(rs.getString("nome_moderadora"));
        r.setDataModeracao(dataHora(rs.getTimestamp("data_moderacao")));
        return r;
    }

    // ------------------------------------------------------------------
    // Contas (RFA03, RFA04)
    // ------------------------------------------------------------------

    /** Lista todas as contas com curso (se for aluna), quem analisou e total de relatos. */
    public List<UsuarioGestao> listarUsuarios() {
        String sql = """
                SELECT u.id_pessoa, p.nome, u.email, u.tipo, u.status,
                       u.data_cadastro, u.data_analise,
                       c.nome  AS curso,
                       pa.nome AS analisado_por,
                       (SELECT COUNT(*) FROM relato r WHERE r.autor_id = u.id_pessoa) AS total_relatos,
                       (SELECT COUNT(*) FROM comunicado cm WHERE cm.pessoa_id = u.id_pessoa) AS total_comunicados
                  FROM usuario u
                  JOIN pessoa p       ON p.id_pessoa = u.id_pessoa
                  LEFT JOIN aluno al  ON al.id_pessoa = u.id_pessoa
                  LEFT JOIN curso c   ON c.id_curso = al.curso_id
                  LEFT JOIN pessoa pa ON pa.id_pessoa = u.id_admin_analise
                 ORDER BY u.data_cadastro DESC
                """;
        List<UsuarioGestao> lista = new ArrayList<>();
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UsuarioGestao u = new UsuarioGestao();
                u.setIdPessoa(rs.getInt("id_pessoa"));
                u.setNome(rs.getString("nome"));
                u.setEmail(rs.getString("email"));
                u.setTipo(rs.getString("tipo"));
                u.setStatus(StatusCadastro.de(rs.getString("status")));
                u.setDataCadastro(dataHora(rs.getTimestamp("data_cadastro")));
                u.setDataAnalise(dataHora(rs.getTimestamp("data_analise")));
                u.setCurso(rs.getString("curso"));
                u.setNomeAnalisadoPor(rs.getString("analisado_por"));
                u.setTotalRelatos(rs.getInt("total_relatos"));
                u.setTotalComunicados(rs.getInt("total_comunicados"));
                lista.add(u);
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar usuárias.", e);
        }
        return lista;
    }

    /**
     * RFA04 - aprova ou rejeita um pedido de criação de conta.
     * Contas de administração também são analisadas, mas por OUTRO administrador
     * (a regra de não analisar a própria conta fica no controller).
     */
    public boolean analisarCadastro(int idPessoa, StatusCadastro decisao, int idAdministradora) {
        String sql = """
                UPDATE usuario
                   SET status = ?, id_admin_analise = ?, data_analise = NOW()
                 WHERE id_pessoa = ?
                """;
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, decisao.name());
            ps.setInt(2, idAdministradora);
            ps.setInt(3, idPessoa);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao analisar o cadastro.", e);
        }
    }

    /**
     * RFA03 - exclui a conta e o perfil de uma usuária.
     * Em uma transação: apaga os relatos dela (comentários vão junto) e depois
     * a pessoa; usuario, perfil, aluno, participações e mensagens saem por CASCADE.
     */
    public void excluirConta(int idPessoa) {
        String sqlVerifica = "SELECT tipo FROM usuario WHERE id_pessoa = ?";
        String sqlRelatos = "DELETE FROM relato WHERE autor_id = ?";
        String sqlPessoa = "DELETE FROM pessoa WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlVerifica)) {
                    ps.setInt(1, idPessoa);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Esta conta não existe mais.");
                        }
                        if ("ADMINISTRADOR".equalsIgnoreCase(rs.getString("tipo"))) {
                            throw new IllegalArgumentException("Contas de administração não podem ser excluídas por este painel.");
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlRelatos)) {
                    ps.setInt(1, idPessoa);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlPessoa)) {
                    ps.setInt(1, idPessoa);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                conn.rollback();
                throw new IllegalArgumentException(
                        "Não foi possível excluir: esta conta ainda é criadora de comunidades ou autora de comunicados.");
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao excluir a conta.", e);
        }
    }

    // ------------------------------------------------------------------
    // Painel inicial
    // ------------------------------------------------------------------

    public ResumoAdministracao carregarResumo() {
        ResumoAdministracao resumo = new ResumoAdministracao();
        try (Connection conn = Conexao.getConnection();
             Statement st = conn.createStatement()) {

            try (ResultSet rs = st.executeQuery("SELECT status, COUNT(*) FROM relato GROUP BY status")) {
                while (rs.next()) {
                    resumo.getRelatosPorStatus().put(StatusRelato.valueOf(rs.getString(1)), rs.getInt(2));
                }
            }
            try (ResultSet rs = st.executeQuery(
                    "SELECT categoria, COUNT(*) FROM relato WHERE status = 'APROVADO' GROUP BY categoria")) {
                while (rs.next()) {
                    resumo.getAprovadosPorCategoria().put(CategoriaRelato.valueOf(rs.getString(1)), rs.getInt(2));
                }
            }
            try (ResultSet rs = st.executeQuery("""
                    SELECT SUM(status = 'PENDENTE'),
                           SUM(status = 'PENDENTE' AND data_cadastro < NOW() - INTERVAL 24 HOUR),
                           SUM(status = 'APROVADO' AND tipo <> 'ADMINISTRADOR')
                      FROM usuario
                    """)) {
                if (rs.next()) {
                    resumo.setCadastrosPendentes(rs.getInt(1));
                    resumo.setCadastrosAtrasados(rs.getInt(2));
                    resumo.setUsuariasAtivas(rs.getInt(3));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM comunidade WHERE status = 'PENDENTE'")) {
                if (rs.next()) {
                    resumo.setComunidadesPendentes(rs.getInt(1));
                }
            }
            try (ResultSet rs = st.executeQuery("""
                    SELECT AVG(TIMESTAMPDIFF(MINUTE, data_envio, data_moderacao)) / 60
                      FROM relato WHERE data_moderacao IS NOT NULL
                    """)) {
                if (rs.next()) {
                    double horas = rs.getDouble(1);
                    resumo.setHorasMediaModeracao(rs.wasNull() ? null : horas);
                }
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao carregar o resumo do painel.", e);
        }
        return resumo;
    }

    private static LocalDateTime dataHora(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}
