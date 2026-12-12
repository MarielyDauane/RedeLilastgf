package controller;

import dao.PerfilDao;
import model.Perfil;

public class PerfilController {
    private final PerfilDao dao = new PerfilDao();

    public Perfil carregarPerfil(int idPessoa) {
        return dao.buscarPorAluno(idPessoa);
    }

    public void salvarPerfil(int idPessoa, String nomePerfil, String bio, String fotoCaminho, String telefone) {
        dao.salvarOuAtualizar(idPessoa, nomePerfil, bio, fotoCaminho, telefone);
    }
}
