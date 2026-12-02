package controller;

import dao.UsuarioDao;
import model.Cidade;
import model.Curso;
import model.Usuario;

import javax.swing.JOptionPane;
import java.util.List;

public class UsuarioController {

    private final UsuarioDao usuarioDao;

    public UsuarioController() {
        this.usuarioDao = new UsuarioDao();
    }

    public Usuario fazerLogin(String email, String senha) {
        if (email == null || email.trim().isEmpty()
                || senha == null || senha.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Preencha e-mail e senha.");
            return null;
        }
        Usuario usuario = usuarioDao.autenticar(email, senha);
        if (usuario != null && "PENDENTE".equalsIgnoreCase(usuario.getStatus())) {
            JOptionPane.showMessageDialog(null, "Seu cadastro ainda está aguardando aprovação do administrador.");
            return null;
        }
        if (usuario != null && "REJEITADO".equalsIgnoreCase(usuario.getStatus())) {
            JOptionPane.showMessageDialog(null, "Seu pedido de cadastro não foi aprovado pela administração.");
            return null;
        }
        if (usuario == null) {
            JOptionPane.showMessageDialog(null, "E-mail ou senha inválidos.");
        }
        return usuario;
    }

    public boolean inserirUsuario(String nome,
                                  String email,
                                  String senha,
                                  String tipo,
                                  String dataNascimento,
                                  Cidade cidade,
                                  Curso curso) {

        if (nome == null || nome.isEmpty() ||
                email == null || email.isEmpty() ||
                senha == null || senha.isEmpty()) {

            JOptionPane.showMessageDialog(null, "Por favor, preencha todos os campos.");
            return false;
        }

        Usuario usuario = new Usuario(nome, email, senha);
        usuario.setTipo(tipo);

        int id = usuarioDao.inserir(usuario, dataNascimento, cidade, curso);

        return id > 0;
    }
    public void atualizarUsuario(int idPessoa, String nome, String email, String senha) {
        if (nome == null || nome.isEmpty() || email == null || email.isEmpty() || senha == null || senha.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Por favor, preencha todos os campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Usuario usuario = new Usuario(nome, email, senha);
        usuario.setIdPessoa(idPessoa);
        usuarioDao.atualizar(usuario);
    }

    public void deletarUsuario(int idPessoa) {
        int confirmacao = JOptionPane.showConfirmDialog(null, "Tem certeza que deseja excluir este usuário?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
        if (confirmacao == JOptionPane.YES_OPTION) {
            usuarioDao.deletar(idPessoa);
        }
    }

    public void aprovarUsuario(int idPessoa) {
        usuarioDao.aprovarUsuario(idPessoa);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDao.listarTodos();
    }
}