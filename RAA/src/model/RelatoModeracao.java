package model;

import java.time.LocalDateTime;

/**
 * Visão de um relato para a administração: além dos dados do relato,
 * traz quem enviou (mesmo quando é anônimo no feed) e quem moderou.
 */
public class RelatoModeracao {

    private int idRelato;
    private String titulo;
    private String descricao;
    private String local;
    private LocalDateTime dataEnvio;
    private boolean anonimo;
    private CategoriaRelato categoria;
    private StatusRelato status;
    private int idAutora;
    private String nomeAutora;
    private String emailAutora;
    private String nomeModeradora;
    private LocalDateTime dataModeracao;

    public int getIdRelato() { return idRelato; }
    public void setIdRelato(int idRelato) { this.idRelato = idRelato; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }

    public boolean isAnonimo() { return anonimo; }
    public void setAnonimo(boolean anonimo) { this.anonimo = anonimo; }

    public CategoriaRelato getCategoria() { return categoria; }
    public void setCategoria(CategoriaRelato categoria) { this.categoria = categoria; }

    public StatusRelato getStatus() { return status; }
    public void setStatus(StatusRelato status) { this.status = status; }

    public int getIdAutora() { return idAutora; }
    public void setIdAutora(int idAutora) { this.idAutora = idAutora; }

    public String getNomeAutora() { return nomeAutora; }
    public void setNomeAutora(String nomeAutora) { this.nomeAutora = nomeAutora; }

    public String getEmailAutora() { return emailAutora; }
    public void setEmailAutora(String emailAutora) { this.emailAutora = emailAutora; }

    public String getNomeModeradora() { return nomeModeradora; }
    public void setNomeModeradora(String nomeModeradora) { this.nomeModeradora = nomeModeradora; }

    public LocalDateTime getDataModeracao() { return dataModeracao; }
    public void setDataModeracao(LocalDateTime dataModeracao) { this.dataModeracao = dataModeracao; }

    /** Nome exibido publicamente (respeita o anonimato). */
    public String getAutoraPublica() {
        return anonimo ? "Anônima" : nomeAutora;
    }
}
