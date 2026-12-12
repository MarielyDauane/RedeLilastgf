package controller;

import dao.ComunicadoDao;
import model.Comunicado;
import model.Usuario;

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
        return "Comunicado publicado! Ele já está visível para toda a rede.";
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

    public List<Comunicado> listarPublicados() {
        return dao.listarTodos();
    }

    public List<Comunicado> listarParaAdministracao(Usuario quem) {
        if (quem == null || !"ADMINISTRADOR".equalsIgnoreCase(quem.getTipo())) {
            throw new IllegalArgumentException("Apenas administradoras podem ver esta lista.");
        }
        return dao.listarTodos();
    }
}
