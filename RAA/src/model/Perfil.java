package model;

public class Perfil {
    private int idPessoa;
    private String nomePerfil;
    private String bio;
    private String fotoCaminho;
    private String telefone;

    public Perfil() {
    }

    public Perfil(int idPessoa, String nomePerfil, String bio, String fotoCaminho, String telefone) {
        this.idPessoa = idPessoa;
        this.nomePerfil = nomePerfil;
        this.bio = bio;
        this.fotoCaminho = fotoCaminho;
        this.telefone = telefone;
    }

    public int getIdPessoa() {
        return idPessoa;
    }

    public void setIdPessoa(int idPessoa) {
        this.idPessoa = idPessoa;
    }

    public String getNomePerfil() {
        return nomePerfil;
    }

    public void setNomePerfil(String nomePerfil) {
        this.nomePerfil = nomePerfil;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getFotoCaminho() {
        return fotoCaminho;
    }

    public void setFotoCaminho(String fotoCaminho) {
        this.fotoCaminho = fotoCaminho;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
}
