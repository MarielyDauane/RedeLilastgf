package model;

public class Voluntario extends Usuario {
    private String contato;
    private String biografia;

    public Voluntario() {}

    public Voluntario(String nome, String email, String senha, String contato) {
        super(nome, email, senha);
        setTipo("VOLUNTARIO");
        this.contato = contato;
    }

    public String getContato() {
        return contato;
    }

    public void setContato(String contato){
    this.contato = contato;
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }
}
