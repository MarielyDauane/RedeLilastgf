package dao;

import model.Cidade;
import model.Curso;
import model.Usuario;
import util.Conexao;

import javax.swing.JOptionPane;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDao {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Usuario autenticar(String email, String senha) {
        String sql = """
            SELECT
               p.id_pessoa,
               p.nome,
               u.email,
               u.senha,
               u.tipo,
               u.status
            FROM usuario u
            INNER JOIN pessoa p
               ON p.id_pessoa = u.id_pessoa
            WHERE u.email = ?
             AND u.senha = ?
            """;
        Usuario usuario = null;
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, senha);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                usuario = new Usuario();
                usuario.setIdPessoa(rs.getInt("id_pessoa"));
                usuario.setNome(rs.getString("nome"));
                usuario.setEmail(rs.getString("email"));
                usuario.setSenha(rs.getString("senha"));
                usuario.setTipo(rs.getString("tipo"));
                usuario.setStatus(rs.getString("status"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao realizar login:\n" + e.getMessage());
        }
        return usuario;
    }

    public int inserir(Usuario usuario,
                       String dataNascimento,
                       Cidade cidade,
                       Curso curso) {
        return inserir(usuario, dataNascimento, cidade, curso, null);
    }

    public int inserir(Usuario usuario,
                       String dataNascimento,
                       Cidade cidade,
                       Curso curso,
                       String cargo) {

        String sqlPessoa = "INSERT INTO pessoa(nome) VALUES(?)";
        String sqlUsuario = "INSERT INTO usuario(id_pessoa, email, senha, tipo, status) VALUES(?, ?, ?, ?, ?)";
        String sqlAluno = "INSERT INTO aluno(id_pessoa, data_nascimento, cidade_id, curso_id) VALUES(?, ?, ?, ?)";
        String sqlAdministrador = "INSERT INTO administrador(id_pessoa) VALUES(?)";
        String sqlGestor = "INSERT INTO gestor_institucional(usuario_id, cargo, cidade_id) VALUES(?, ?, ?)";
        String sqlVoluntario = "INSERT INTO voluntario(usuario_id, contato) VALUES(?, NULL)";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            int pessoaId;
            try (PreparedStatement ps = conn.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, usuario.getNome());
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                if (!rs.next()) {
                    conn.rollback();
                    return 0;
                }
                pessoaId = rs.getInt(1);
                usuario.setIdPessoa(pessoaId);
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlUsuario)) {
                ps.setInt(1, pessoaId);
                ps.setString(2, usuario.getEmail());
                ps.setString(3, usuario.getSenha());
                ps.setString(4, usuario.getTipo());
                ps.setString(5, "PENDENTE");
                ps.executeUpdate();
            }

            if ("ALUNA".equalsIgnoreCase(usuario.getTipo()) || "ALUNO".equalsIgnoreCase(usuario.getTipo())) {
                try (PreparedStatement ps = conn.prepareStatement(sqlAluno)) {
                    ps.setInt(1, pessoaId);
                    ps.setDate(2, Date.valueOf(LocalDate.parse(dataNascimento, formatter)));
                    ps.setInt(3, cidade.getIdCidade());
                    ps.setInt(4, curso.getIdCurso());
                    ps.executeUpdate();
                }
            } else if ("ADMINISTRADOR".equalsIgnoreCase(usuario.getTipo())) {
                try (PreparedStatement ps = conn.prepareStatement(sqlAdministrador)) {
                    ps.setInt(1, pessoaId);
                    ps.executeUpdate();
                }
            } else if ("GESTOR_INSTITUCIONAL".equalsIgnoreCase(usuario.getTipo())) {
                try (PreparedStatement ps = conn.prepareStatement(sqlGestor)) {
                    ps.setInt(1, pessoaId);
                    ps.setString(2, cargo);
                    ps.setInt(3, cidade.getIdCidade());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(sqlVoluntario)) {
                    ps.setInt(1, pessoaId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return pessoaId;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao cadastrar usuário:\n" + e.getMessage());
        }

        return 0;
    }

    public void deletar(int idPessoa) {
        String sql = "DELETE FROM pessoa WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, idPessoa);
            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas > 0) {
                JOptionPane.showMessageDialog(null, "Usuário excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Nenhum usuário encontrado com esse ID.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "Não é possível excluir este usuário pois ele possui vínculos.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao excluir usuário: " + e.getMessage());
        }
    }

    public void atualizar(Usuario usuario) {
        String sqlPessoa = "UPDATE pessoa SET nome = ? WHERE id_pessoa = ?";
        String sqlUsuario = "UPDATE usuario SET email = ?, senha = ? WHERE id_pessoa = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPessoa = conn.prepareStatement(sqlPessoa);
                 PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario)) {

                stmtPessoa.setString(1, usuario.getNome());
                stmtPessoa.setInt(2, usuario.getIdPessoa());
                stmtPessoa.executeUpdate();

                stmtUsuario.setString(1, usuario.getEmail());
                stmtUsuario.setString(2, usuario.getSenha());
                stmtUsuario.setInt(3, usuario.getIdPessoa());
                int linhasAfetadas = stmtUsuario.executeUpdate();

                if (linhasAfetadas > 0) {
                    JOptionPane.showMessageDialog(null, "Dados do usuário atualizados com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhum usuário encontrado para atualizar.");
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "Já existe outro usuário usando este e-mail.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar usuário: " + e.getMessage());
        }
    }

    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();

        String sql = """
            SELECT
               p.id_pessoa,
               p.nome,
               u.email,
               u.senha,
               u.tipo,
               u.status
            FROM usuario u
            INNER JOIN pessoa p
               ON u.id_pessoa = p.id_pessoa
            ORDER BY p.nome
            """;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdPessoa(rs.getInt("id_pessoa"));
                usuario.setNome(rs.getString("nome"));
                usuario.setEmail(rs.getString("email"));
                usuario.setSenha(rs.getString("senha"));
                usuario.setTipo(rs.getString("tipo"));
                usuario.setStatus(rs.getString("status"));

                usuarios.add(usuario);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar usuários: " + e.getMessage());
        }

        return usuarios;
    }

    public void aprovarUsuario(int idPessoa) {
        String sql = "UPDATE usuario SET status='APROVADO' WHERE id_pessoa=?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPessoa);
            ps.executeUpdate();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }
}