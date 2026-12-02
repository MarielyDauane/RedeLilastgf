package controller;

import dao.GestorDao;
import model.GestorInstitucional;

public class GestorController {
    private final GestorDao dao = new GestorDao();

    public void cadastrarGestor(String nome, String email, String senha, String telefone) {
        GestorInstitucional gestor = new GestorInstitucional(nome, email, senha, telefone);
        dao.cadastrarGestor(gestor);
    }

    public GestorInstitucional mostrarInfos(int idPessoa) {
        return dao.mostrarInfos(idPessoa);
    }

    public void atualizarGestor(int idPessoa, String nome, String email, String telefone) {
        GestorInstitucional gestor = new GestorInstitucional();
        gestor.setIdPessoa(idPessoa);
        gestor.setNome(nome);
        gestor.setEmail(email);
        gestor.setTelefone(telefone);

        dao.atualizarGestor(gestor);
    }

    public void deletarGestor(int idPessoa) {
        dao.deletarGestor(idPessoa);
    }
}
