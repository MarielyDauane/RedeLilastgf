package model;

import java.time.LocalDateTime;

public class Comunidade {
    private final int idComunidade;
    private final String nome;
    private final String descricao;
    private final StatusComunidade status;
    private final int idCriador;
    private final String nomeCriador;
    private final LocalDateTime dataCriacao;
    private final int totalMembros;
    private final boolean participando;
    private final byte[] foto;

    public Comunidade(int idComunidade, String nome, String descricao, StatusComunidade status,
                      int idCriador, String nomeCriador, LocalDateTime dataCriacao,
                      int totalMembros, boolean participando, byte[] foto) {
        this.idComunidade = idComunidade;
        this.nome = nome;
        this.descricao = descricao;
        this.status = status;
        this.idCriador = idCriador;
        this.nomeCriador = nomeCriador;
        this.dataCriacao = dataCriacao;
        this.totalMembros = totalMembros;
        this.participando = participando;
        this.foto = foto;
    }

    public Comunidade comFoto(byte[] novaFoto) {
        return new Comunidade(idComunidade, nome, descricao, status, idCriador, nomeCriador,
                dataCriacao, totalMembros, participando, novaFoto);
    }

    public int getIdComunidade() { return idComunidade; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public StatusComunidade getStatus() { return status; }
    public int getIdCriador() { return idCriador; }
    public String getNomeCriador() { return nomeCriador; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public int getTotalMembros() { return totalMembros; }
    public boolean isParticipando() { return participando; }
    public byte[] getFoto() { return foto; }
}
