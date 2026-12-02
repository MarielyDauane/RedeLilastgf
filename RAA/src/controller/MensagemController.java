package controller;

import dao.MensagemDao;
import model.Mensagem;
import util.ErroBancoException;
import util.ImagemUtil;

import java.io.File;

import java.sql.SQLException;
import java.util.List;

public class MensagemController {

    private static final int HISTORICO = 100;
    private static final int TAMANHO_MAXIMO = 1000;
    private static final int TAMANHO_MAXIMO_IMAGEM = 3 * 1024 * 1024;

    private final MensagemDao dao = new MensagemDao();

    public List<Mensagem> carregarHistorico(int idComunidade, int idPessoa) {
        try {
            return dao.ultimas(idComunidade, idPessoa, HISTORICO);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao carregar as mensagens.", e);
        }
    }

    public List<Mensagem> buscarNovas(int idComunidade, int idPessoa, int ultimoId) {
        try {
            return dao.apos(idComunidade, idPessoa, ultimoId);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao buscar novas mensagens.", e);
        }
    }

    public byte[] prepararImagem(File arquivo) {
        return ImagemUtil.prepararImagemChat(arquivo);
    }

    public void enviar(int idComunidade, int idPessoa, String texto) {
        enviar(idComunidade, idPessoa, texto, null);
    }

    public void enviar(int idComunidade, int idPessoa, String texto, byte[] imagem) {
        texto = texto == null ? "" : texto.trim();
        if (imagem != null && imagem.length == 0) {
            imagem = null;
        }
        if (texto.isEmpty() && imagem == null) {
            throw new IllegalArgumentException("Escreva uma mensagem ou escolha uma imagem antes de enviar.");
        }
        if (imagem != null && imagem.length > TAMANHO_MAXIMO_IMAGEM) {
            throw new IllegalArgumentException("A imagem ficou grande demais para enviar.");
        }
        if (texto.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("A mensagem pode ter no máximo " + TAMANHO_MAXIMO + " caracteres.");
        }
        try {
            if (!dao.inserir(idComunidade, idPessoa, texto, imagem)) {
                throw new IllegalArgumentException("Você precisa participar da comunidade para enviar mensagens.");
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao enviar a mensagem.", e);
        }
    }
}
