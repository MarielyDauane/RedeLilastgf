package model;

import java.time.LocalDateTime;

/** Dados da tela "Meu perfil" da administradora: cadastro + atuação na moderação. */
public class PerfilAdministrador {

    private int idPessoa;
    private String nome;
    private String email;
    private String telefone;
    private String bio;
    private int relatosModerados;
    private int cadastrosAnalisados;
    private LocalDateTime ultimaDecisao;

    public int getIdPessoa() { return idPessoa; }
    public void setIdPessoa(int idPessoa) { this.idPessoa = idPessoa; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public int getRelatosModerados() { return relatosModerados; }
    public void setRelatosModerados(int relatosModerados) { this.relatosModerados = relatosModerados; }

    public int getCadastrosAnalisados() { return cadastrosAnalisados; }
    public void setCadastrosAnalisados(int cadastrosAnalisados) { this.cadastrosAnalisados = cadastrosAnalisados; }

    public LocalDateTime getUltimaDecisao() { return ultimaDecisao; }
    public void setUltimaDecisao(LocalDateTime ultimaDecisao) { this.ultimaDecisao = ultimaDecisao; }
}
