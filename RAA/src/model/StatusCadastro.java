package model;

/** Situação do pedido de criação de conta (coluna usuario.status). */
public enum StatusCadastro {
    PENDENTE("Pendente"),
    APROVADO("Aprovado"),
    REJEITADO("Rejeitado");

    private final String rotulo;

    StatusCadastro(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public static StatusCadastro de(String valor) {
        if (valor == null) {
            return PENDENTE;
        }
        return valueOf(valor.trim().toUpperCase());
    }
}
