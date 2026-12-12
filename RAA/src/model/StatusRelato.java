package model;

public enum StatusRelato {
    PENDENTE("Pendente"),
    EM_ANALISE("Em análise"),
    APROVADO("Aprovado"),
    REJEITADO("Rejeitado");

    private final String rotulo;

    StatusRelato(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public boolean aguardandoModeracao() {
        return this == PENDENTE || this == EM_ANALISE;
    }
}
