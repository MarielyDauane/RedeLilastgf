package model;

public enum StatusComunidade {
    PENDENTE("Pendente"),
    APROVADO("Aprovada"),
    REPROVADO("Reprovada");

    private final String rotulo;

    StatusComunidade(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
