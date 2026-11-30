package controller; // Ajuste para o nome exato do seu pacote controller

import dao.PerfilDao;
import model.Perfil;

public class PerfilController {
    private PerfilDao perfilDao;

    public PerfilController() {
        this.perfilDao = new PerfilDao();
    }

    // Método inteligente: se o usuário já tem perfil, atualiza; se não tem, cria!
    public String salvarPerfil(int idPessoa, String nomePerfil, String bio, String fotoCaminho, String telefone) {
        if (nomePerfil == null || nomePerfil.trim().isEmpty()) {
            return "O nome de perfil é obrigatório.";
        }

        Perfil perfilExistente = perfilDao.buscarPorIdPessoa(idPessoa);
        Perfil perfil = new Perfil(idPessoa, nomePerfil.trim(), bio, fotoCaminho, telefone);

        boolean sucesso;
        if (perfilExistente == null) {
            sucesso = perfilDao.inserir(perfil);
        } else {
            sucesso = perfilDao.atualizar(perfil);
        }

        if (sucesso) {
            return "Perfil salvo com sucesso!";
        } else {
            return "Erro ao salvar perfil. Verifique se o nome de perfil ou telefone já está em uso.";
        }
    }

    public Perfil carregarPerfil(int idPessoa) {
        return perfilDao.buscarPorIdPessoa(idPessoa);
    }
}