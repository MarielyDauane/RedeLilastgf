package model;


public class GestorInstitucional extends Usuario {

    public static final String TIPO = "GESTOR_INSTITUCIONAL";

    private int idGestor;      // id da linha na tabela gestor_institucional
    private String telefone;
    private String cargo;
    private Cidade cidade;

    public GestorInstitucional() {
        setTipo(TIPO);
    }

    public GestorInstitucional(String nome, String email, String senha, String telefone) {
        super(nome, email, senha);
        setTipo(TIPO);
        this.telefone = telefone;
    }

    public GestorInstitucional(String nome, String email, String senha, String telefone,
                               String cargo, Cidade cidade) {
        this(nome, email, senha, telefone);
        this.cargo = cargo;
        this.cidade = cidade;
    }

    public int getIdGestor() {
        return idGestor;
    }

    public void setIdGestor(int idGestor) {
        this.idGestor = idGestor;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public Cidade getCidade() {
        return cidade;
    }

    public void setCidade(Cidade cidade) {
        this.cidade = cidade;
    }
}
