package controller;

import dao.ComunidadeDao;
import model.Comunidade;
import model.StatusComunidade;
import model.Usuario;
import util.ErroBancoException;
import util.ImagemUtil;

import java.io.File;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class ComunidadeController {
    private final ComunidadeDao dao = new ComunidadeDao();

    public byte[] prepararFoto(File arquivo) {
        return ImagemUtil.prepararFoto(arquivo);
    }

    public void trocarFoto(int idComunidade, int idPessoa, byte[] foto) {
        if (foto == null || foto.length == 0) {
            throw new IllegalArgumentException("Escolha uma imagem.");
        }
        try {
            if (!dao.atualizarFoto(idComunidade, idPessoa, foto)) {
                throw new IllegalArgumentException("Apenas a criadora da comunidade pode trocar a foto.");
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao salvar a foto da comunidade.", e);
        }
    }

    public void solicitarComunidade(String nome, String descricao, int idPessoa) {
        solicitarComunidade(nome, descricao, idPessoa, null);
    }

    public void solicitarComunidade(String nome, String descricao, int idPessoa, byte[] foto) {
        nome = nome == null ? "" : nome.trim();
        descricao = descricao == null ? "" : descricao.trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome da comunidade.");
        }
        if (nome.length() > 100) {
            throw new IllegalArgumentException("O nome pode ter no máximo 100 caracteres.");
        }
        if (descricao.isEmpty()) {
            throw new IllegalArgumentException("Descreva a comunidade.");
        }
        try {
            if (!dao.inserir(idPessoa, nome, descricao, foto)) {
                throw new IllegalArgumentException("Gestores institucionais não podem criar comunidades.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Já existe uma comunidade com esse nome.");
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao solicitar a comunidade.", e);
        }
    }

    public List<Comunidade> listarAprovadas(int idPessoa) {
        try {
            return dao.listarAprovadas(idPessoa);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar as comunidades.", e);
        }
    }

    public List<Comunidade> listarMinhasComunidades(int idPessoa) {
        try {
            return dao.listarDaPessoa(idPessoa);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar suas comunidades.", e);
        }
    }

    public List<Comunidade> listarMinhasSolicitacoes(int idPessoa) {
        try {
            return dao.listarSolicitacoes(idPessoa);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar suas solicitações.", e);
        }
    }

    public List<Comunidade> listarPendentes(Usuario quem) {
        exigirAdministrador(quem);
        try {
            return dao.listarPendentes();
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar as solicitações pendentes.", e);
        }
    }

    public void aprovar(Usuario quem, int idComunidade) {
        decidir(quem, idComunidade, StatusComunidade.APROVADO);
    }

    public void reprovar(Usuario quem, int idComunidade) {
        decidir(quem, idComunidade, StatusComunidade.REPROVADO);
    }

    public void excluir(Usuario quem, int idComunidade) {
        if (quem == null || !"ADMINISTRADOR".equalsIgnoreCase(quem.getTipo())) {
            throw new IllegalArgumentException("Apenas administradoras podem excluir comunidades.");
        }
        try {
            if (!dao.excluir(idComunidade)) {
                throw new IllegalArgumentException("Essa comunidade não existe mais.");
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao excluir a comunidade.", e);
        }
    }

    public void entrar(int idComunidade, int idPessoa) {
        try {
            dao.entrar(idComunidade, idPessoa);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao entrar na comunidade.", e);
        }
    }

    public void sair(int idComunidade, int idPessoa) {
        try {
            dao.sair(idComunidade, idPessoa);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao sair da comunidade.", e);
        }
    }

    private void decidir(Usuario quem, int idComunidade, StatusComunidade status) {
        exigirAdministrador(quem);
        try {
            if (!dao.atualizarStatus(idComunidade, status)) {
                throw new IllegalArgumentException("Essa solicitação já foi analisada.");
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao atualizar a comunidade.", e);
        }
    }

    private void exigirAdministrador(Usuario quem) {
        if (quem == null || !"ADMINISTRADOR".equalsIgnoreCase(quem.getTipo())) {
            throw new IllegalArgumentException("Apenas administradoras podem analisar solicitações.");
        }
    }
}
