package model;

public class Campus {
    private int idCampus;
    private String nome;

    public Campus() {}

    public Campus(String nome) {
        this.nome = nome;
    }

    public Campus(int idCampus, String nome) {
        this.idCampus = idCampus;
        this.nome = nome;
    }

    public int getIdCampus() {
        return idCampus;
    }

    public void setIdCampus(int idCampus) {
        this.idCampus = idCampus;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}
