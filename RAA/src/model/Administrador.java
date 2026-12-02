package model;

/**
 * Administradora do sistema. É uma especialização de Usuario
 * (tabela administrador com o mesmo id_pessoa de usuario).
 */
public class Administrador extends Usuario {

    public Administrador() {
        setTipo(TipoUsuario.ADMINISTRADOR.name());
    }

    public Administrador(String nome, String email, String senha) {
        super(nome, email, senha);
        setTipo(TipoUsuario.ADMINISTRADOR.name());
    }

    public static Administrador de(Usuario usuario) {
        Administrador adm = new Administrador();
        adm.setIdPessoa(usuario.getIdPessoa());
        adm.setNome(usuario.getNome());
        adm.setEmail(usuario.getEmail());
        adm.setStatus(usuario.getStatus());
        return adm;
    }

    @Override
    public void criarConta() {
        // Contas de administração são criadas direto no banco (modulo_administrador.sql).
    }
}
