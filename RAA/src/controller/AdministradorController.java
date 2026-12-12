package controller;

import dao.AdministradorDao;
import model.*;

import java.util.List;

public class AdministradorController {
    private final AdministradorDao dao;
    private final Administrador logada;
    private final ComunidadeController comunidades = new ComunidadeController();
    private final ComunicadoController comunicados = new ComunicadoController();

    public AdministradorController(Administrador logada) {
        this(logada, new AdministradorDao());
    }

    public AdministradorController(Administrador logada, AdministradorDao dao) {
        this.logada = logada;
        this.dao = dao;
    }

    public Administrador getLogada() {
        return logada;
    }

    public ResumoAdministracao carregarResumo() {
        return dao.carregarResumo();
    }

    public List<RelatoModeracao> listarFilaModeracao() {
        return dao.listarRelatos(StatusRelato.PENDENTE, StatusRelato.EM_ANALISE);
    }

    public List<RelatoModeracao> listarRelatos(StatusRelato status) {
        return dao.listarRelatos(status);
    }

    public List<RelatoModeracao> listarTodosRelatos() {
        return dao.listarRelatos();
    }

    public List<RelatoModeracao> listarFeed() {
        return dao.listarRelatos(StatusRelato.APROVADO);
    }

    public void aprovarRelato(RelatoModeracao relato) {
        moderar(relato, StatusRelato.APROVADO);
    }

    public void rejeitarRelato(RelatoModeracao relato) {
        moderar(relato, StatusRelato.REJEITADO);
    }

    private void moderar(RelatoModeracao relato, StatusRelato decisao) {
        if (!relato.getStatus().aguardandoModeracao()) {
            throw new IllegalArgumentException("Este relato já foi moderado.");
        }
        if (!dao.moderarRelato(relato.getIdRelato(), decisao, logada.getIdPessoa())) {
            throw new IllegalArgumentException("Este relato já foi moderado por outra administradora. Atualize a lista.");
        }
    }

    public void excluirRelato(RelatoModeracao relato) {
        if (relato.getStatus().aguardandoModeracao()) {
            throw new IllegalArgumentException("Relatos pendentes devem ser aprovados ou rejeitados, não excluídos.");
        }
        if (!dao.excluirRelato(relato.getIdRelato())) {
            throw new IllegalArgumentException("Este relato não existe mais. Atualize a lista.");
        }
    }

    public List<UsuarioGestao> listarUsuarios() {
        return dao.listarUsuarios();
    }

    public void aprovarCadastro(UsuarioGestao usuario) {
        analisar(usuario, StatusCadastro.APROVADO);
    }

    public void rejeitarCadastro(UsuarioGestao usuario) {
        analisar(usuario, StatusCadastro.REJEITADO);
    }

    private void analisar(UsuarioGestao usuario, StatusCadastro decisao) {
        if (usuario.getIdPessoa() == logada.getIdPessoa()) {
            throw new IllegalArgumentException("Você não pode analisar a sua própria conta.");
        }
        if (usuario.getStatus() == decisao) {
            throw new IllegalArgumentException("Este cadastro já está " + decisao.getRotulo().toLowerCase() + ".");
        }
        if (!dao.analisarCadastro(usuario.getIdPessoa(), decisao, logada.getIdPessoa())) {
            throw new IllegalArgumentException("Esta conta não existe mais. Atualize a lista.");
        }
    }

    public void excluirConta(UsuarioGestao usuario) {
        if (usuario.getIdPessoa() == logada.getIdPessoa()) {
            throw new IllegalArgumentException("Você não pode excluir a própria conta por aqui.");
        }
        if (usuario.isAdministrador()) {
            throw new IllegalArgumentException("Contas de administração não podem ser excluídas por este painel.");
        }
        dao.excluirConta(usuario.getIdPessoa());
    }

    public List<Comunidade> listarComunidadesPendentes() {
        return comunidades.listarPendentes(logada);
    }

    public void aprovarComunidade(Comunidade comunidade) {
        comunidades.aprovar(logada, comunidade.getIdComunidade());
    }

    public void reprovarComunidade(Comunidade comunidade) {
        comunidades.reprovar(logada, comunidade.getIdComunidade());
    }

    public List<Comunicado> listarComunicadosPublicados() {
        return comunicados.listarParaAdministracao(logada);
    }

    public PerfilAdministrador carregarMeuPerfil() {
        return dao.carregarPerfil(logada.getIdPessoa());
    }

    public List<RelatoModeracao> listarMinhasModeracoes() {
        return dao.listarModeradosPor(logada.getIdPessoa(), 5);
    }

    public void salvarMeuPerfil(String nome, String email, String telefone, String bio,
                                String novaSenha, String confirmacao) {
        nome = nome == null ? "" : nome.trim();
        email = email == null ? "" : email.trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o seu nome.");
        }
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        if (novaSenha != null && !novaSenha.isEmpty()) {
            if (novaSenha.length() < 6) {
                throw new IllegalArgumentException("A nova senha precisa ter pelo menos 6 caracteres.");
            }
            if (!novaSenha.equals(confirmacao)) {
                throw new IllegalArgumentException("A confirmação não confere com a nova senha.");
            }
        }
        dao.atualizarPerfil(logada.getIdPessoa(), nome, email, telefone, bio, novaSenha);
        logada.setNome(nome);
        logada.setEmail(email);
        if (novaSenha != null && !novaSenha.isEmpty()) {
            logada.setSenha(novaSenha);
        }
    }
}
