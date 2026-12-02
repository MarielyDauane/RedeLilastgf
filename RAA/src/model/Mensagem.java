package model;

import java.time.LocalDateTime;

public class Mensagem {
    private final int idMensagem;
    private final int idPessoa;
    private final String nomeAutor;
    private final String texto;
    private final LocalDateTime dataEnvio;
    private final byte[] imagem; // JPEG; null quando a mensagem é só texto

    public Mensagem(int idMensagem, int idPessoa, String nomeAutor, String texto, LocalDateTime dataEnvio, byte[] imagem) {
        this.idMensagem = idMensagem;
        this.idPessoa = idPessoa;
        this.nomeAutor = nomeAutor;
        this.texto = texto;
        this.dataEnvio = dataEnvio;
        this.imagem = imagem;
    }

    public int getIdMensagem() { return idMensagem; }
    public int getIdPessoa() { return idPessoa; }
    public String getNomeAutor() { return nomeAutor; }
    public String getTexto() { return texto; }
    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public byte[] getImagem() { return imagem; }
    public boolean temImagem() { return imagem != null && imagem.length > 0; }
}
