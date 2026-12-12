package controller;

import dao.VoluntarioDao;
import model.Voluntario;

import java.util.List;

public class VoluntarioController {
    private VoluntarioDao dao = new VoluntarioDao();

    public boolean cadastrarVoluntario(String nome, String email, String senha, String contato) {
        Voluntario voluntario = new Voluntario();
        voluntario.setNome(nome);
        voluntario.setEmail(email);
        voluntario.setSenha(senha);
        voluntario.setContato(contato);

        return dao.cadastrarVoluntario(voluntario);
    }

    public Voluntario mostrarInfos(int idPessoa) {
        return dao.mostrarInfos(idPessoa);
    }

    public boolean atualizarVoluntario(int idPessoa, String nome, String email, String contato, String biografia) {
        if (nome == null || nome.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            return false;
        }

        Voluntario voluntario = new Voluntario();
        voluntario.setIdPessoa(idPessoa);
        voluntario.setNome(nome.trim());
        voluntario.setEmail(email.trim());
        voluntario.setContato(contato);
        voluntario.setBiografia(biografia);

        return dao.atualizarVoluntario(voluntario);
    }

    public List<Voluntario> listarVoluntarios() {
        return dao.listarVoluntarios();
    }

    public boolean deletarVoluntario(int idPessoa) {
        return dao.deletarVoluntario(idPessoa);
    }
}
