package controller;

import dao.AdministradorDao;
import model.*;

import java.util.List;

/**
 * Regras do módulo de administração. Sempre trabalha em nome da
 * administradora logada, que fica registrada em cada decisão.
 *
 * Mensagens de regra de negócio saem como IllegalArgumentException
 * (Mensagens.erro mostra como aviso, não como erro).
 */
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

    // ---------------- Painel ----------------

    public ResumoAdministracao carregarResumo() {
        return dao.carregarResumo();
    }

    // ---------------- Relatos ----------------

    /** Relatos pendentes ou em análise (fila de moderação). */
    public List<RelatoModeracao> listarFilaModeracao() {
        return dao.listarRelatos(StatusRelato.PENDENTE, StatusRelato.EM_ANALISE);
    }

    public List<RelatoModeracao> listarRelatos(StatusRelato status) {
        return dao.listarRelatos(status);
    }

    /** Todos os relatos, de qualquer status (a tela filtra por aba). */
    public List<RelatoModeracao> listarTodosRelatos() {
        return dao.listarRelatos();
    }

    /** RFA06 - feed: relatos aprovados. */
    public List<RelatoModeracao> listarFeed() {
        return dao.listarRelatos(StatusRelato.APROVADO);
    }

    /** RFA01 */
    public void aprovarRelato(RelatoModeracao relato) {
        moderar(relato, StatusRelato.APROVADO);
    }

    /** RFA01 */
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

    /** RFA02 */
    public void excluirRelato(RelatoModeracao relato) {
        if (relato.getStatus().aguardandoModeracao()) {
            throw new IllegalArgumentException("Relatos pendentes devem ser aprovados ou rejeitados, não excluídos.");
        }
        if (!dao.excluirRelato(relato.getIdRelato())) {
            throw new IllegalArgumentException("Este relato não existe mais. Atualize a lista.");
        }
    }

    // ---------------- Contas ----------------

    public List<UsuarioGestao> listarUsuarios() {
        return dao.listarUsuarios();
    }

    /** RFA04 */
    public void aprovarCadastro(UsuarioGestao usuario) {
        analisar(usuario, StatusCadastro.APROVADO);
    }

    /** RFA04 */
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

    /** RFA03 */
    public void excluirConta(UsuarioGestao usuario) {
        if (usuario.getIdPessoa() == logada.getIdPessoa()) {
            throw new IllegalArgumentException("Você não pode excluir a própria conta por aqui.");
        }
        if (usuario.isAdministrador()) {
            throw new IllegalArgumentException("Contas de administração não podem ser excluídas por este painel.");
        }
        dao.excluirConta(usuario.getIdPessoa());
    }

    // ---------------- Comunidades ----------------

    /** Solicitações de comunidade aguardando análise. */
    public List<Comunidade> listarComunidadesPendentes() {
        return comunidades.listarPendentes(logada);
    }

    public void aprovarComunidade(Comunidade comunidade) {
        comunidades.aprovar(logada, comunidade.getIdComunidade());
    }

    public void reprovarComunidade(Comunidade comunidade) {
        comunidades.reprovar(logada, comunidade.getIdComunidade());
    }

    // ---------------- Comunicados ----------------

    /** Comunicados (de gestores e voluntárias) aguardando aprovação. */
    public List<Comunicado> listarComunicadosPendentes() {
        return comunicados.listarPendentes(logada);
    }

    public void aprovarComunicado(Comunicado comunicado) {
        comunicados.aprovar(logada, comunicado.getId());
    }

    public void reprovarComunicado(Comunicado comunicado) {
        comunicados.reprovar(logada, comunicado.getId());
    }

    // ---------------- Meu perfil ----------------

    public PerfilAdministrador carregarMeuPerfil() {
        return dao.carregarPerfil(logada.getIdPessoa());
    }

    public List<RelatoModeracao> listarMinhasModeracoes() {
        return dao.listarModeradosPor(logada.getIdPessoa(), 5);
    }

    /** Valida e salva; senha em branco mantém a atual. */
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
