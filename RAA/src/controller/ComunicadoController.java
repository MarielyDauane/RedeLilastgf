package controller;

import dao.ComunicadoDao;
import model.Comunicado;
import model.Usuario;
import util.ErroBancoException;

import java.sql.SQLException;

import java.util.List;

public class ComunicadoController {
    private ComunicadoDao dao = new ComunicadoDao();

    public boolean publicarComunicado(int idAutor, String titulo, String conteudo) {
        if (titulo == null || titulo.trim().isEmpty()
                || conteudo == null || conteudo.trim().isEmpty()) {
            return false;
        }

        Usuario autor = new Usuario();
        autor.setIdPessoa(idAutor);

        Comunicado comunicado = new Comunicado();
        comunicado.setTitulo(titulo.trim());
        comunicado.setConteudo(conteudo.trim());
        comunicado.setAutor(autor);

        return dao.publicarComunicado(comunicado);
    }

    public String getMensagemSucesso() {
        return "Comunicado enviado! Ele aparecerá para a rede depois que a administração aprovar.";
    }

    public boolean excluirComunicado(int idComunicado, int idUsuarioLogado, String tipoUsuario) {
        int idAutor = dao.buscarIdAutor(idComunicado);
        if (idAutor == 0) {
            return false;
        }

        boolean ehAdmin = "ADMINISTRADOR".equalsIgnoreCase(tipoUsuario);
        boolean ehAutor = (idAutor == idUsuarioLogado);

        if (!ehAdmin && !ehAutor) {
            return false;
        }
        return dao.excluirComunicado(idComunicado);
    }

    public List<Comunicado> listarPorAutor(int idAutor) {
        return dao.listarPorAutor(idAutor);
    }

    /** Somente comunicados aprovados. */
    public List<Comunicado> listarPublicados() {
        return dao.listarTodos();
    }

    // ---------------- Aprovação (administração) ----------------

    public List<Comunicado> listarPendentes(Usuario quem) {
        exigirAdministrador(quem);
        try {
            return dao.listarPendentes();
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao carregar os comunicados pendentes.", e);
        }
    }

    public void aprovar(Usuario quem, int idComunicado) {
        decidir(quem, idComunicado, Comunicado.APROVADO);
    }

    public void reprovar(Usuario quem, int idComunicado) {
        decidir(quem, idComunicado, Comunicado.REPROVADO);
    }

    private void decidir(Usuario quem, int idComunicado, String status) {
        exigirAdministrador(quem);
        try {
            if (!dao.atualizarStatus(idComunicado, status)) {
                throw new IllegalArgumentException("Esse comunicado já foi analisado.");
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao atualizar o comunicado.", e);
        }
    }

    private void exigirAdministrador(Usuario quem) {
        if (quem == null || !"ADMINISTRADOR".equalsIgnoreCase(quem.getTipo())) {
            throw new IllegalArgumentException("Apenas administradoras podem analisar comunicados.");
        }
    }
}