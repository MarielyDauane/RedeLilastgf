package view.Comunidade;

import view.Componentes.Icones;
import view.Componentes.Tema;
import controller.ComunidadeController;
import model.Comunidade;
import model.Usuario;
import util.Mensagens;
import util.Tarefa;
import view.Componentes.Banner;
import view.Componentes.Botoes;
import view.Componentes.CartaoArredondado;
import view.Componentes.EscolherImagem;
import view.Componentes.ListaVertical;
import view.Componentes.Medalha;
import view.Componentes.PainelRolavel;
import view.Componentes.Pilha;
import view.Componentes.Selo;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.io.File;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class PainelComunidades extends JPanel {
    private static final String EXPLORAR = "explorar";
    private static final String MINHAS = "minhas";
    private static final String SOLICITACOES = "solicitacoes";
    private static final String APROVACOES = "aprovacoes";
    private static final String TELA_LISTA = "lista";
    private static final String TELA_CHAT = "chat";
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private final ComunidadeController controller = new ComunidadeController();
    private final Usuario usuario;

    private final CardLayout telas = new CardLayout();
    private final JPanel conteudo = new JPanel(new BorderLayout());
    private final PainelChat chat;
    private final ListaVertical listaExplorar = new ListaVertical();
    private final ListaVertical listaMinhas = new ListaVertical();
    private final ListaVertical listaSolicitacoes = new ListaVertical();
    private final ListaVertical listaAprovacoes = new ListaVertical();

    private final JTextField campoBusca = new JTextField();
    private final JTextField campoNome = new JTextField();
    private final JTextArea campoDescricao = new JTextArea(3, 20);
    private JButton botaoSolicitar;
    private JButton botaoEscolherFoto;
    private JButton botaoRemoverFoto;
    private final JPanel previaFoto = new JPanel(new BorderLayout());
    private byte[] fotoEscolhida;
    private JScrollPane rolagem;
    private JPanel painelExplorar;
    private JPanel painelMinhas;
    private JPanel painelSolicitacoes;
    private JPanel painelAprovacoes;

    private String abaAtual = EXPLORAR;
    private boolean chatAberto;
    private List<Comunidade> todasExplorar = new ArrayList<>();

    public PainelComunidades(Usuario usuario) {
        this.usuario = usuario;
        this.chat = new PainelChat(usuario, this::fecharChat);
        setLayout(telas);
        setBackground(Tema.FUNDO_APP);
        add(criarTelaLista(), TELA_LISTA);
        add(chat, TELA_CHAT);
    }

    private boolean ehAdministrador() {
        return "ADMINISTRADOR".equalsIgnoreCase(usuario.getTipo());
    }

    private JPanel criarTelaLista() {
        painelExplorar = criarAbaExplorar();
        painelMinhas = new Pilha(0).adicionar(listaMinhas, 0);
        painelSolicitacoes = criarAbaSolicitacoes();
        painelAprovacoes = new Pilha(0).adicionar(listaAprovacoes, 0);

        Pilha pagina = new Pilha(0);
        pagina.adicionar(new Banner("Comunidades",
                "Espaços para se conectar com outras mulheres, projetos e iniciativas", Icones::grupo), 6);
        pagina.adicionar(criarAbas(), 8);
        conteudo.setOpaque(false);
        conteudo.add(painelExplorar, BorderLayout.CENTER);
        pagina.adicionar(conteudo, 0);

        PainelRolavel corpo = new PainelRolavel(new BorderLayout());
        corpo.setOpaque(false);
        corpo.setBorder(new EmptyBorder(22, 28, 16, 20));
        corpo.add(pagina, BorderLayout.NORTH);

        rolagem = new JScrollPane(corpo);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(28);

        JPanel tela = new JPanel(new BorderLayout());
        tela.setBackground(Tema.FUNDO_APP);
        tela.add(rolagem, BorderLayout.CENTER);
        return tela;
    }

    private JPanel criarAbas() {
        JPanel abas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        abas.setOpaque(false);
        abas.setBorder(new EmptyBorder(0, 1, 0, 0));
        ButtonGroup grupo = new ButtonGroup();
        adicionarAba(abas, grupo, "Explorar", EXPLORAR).setSelected(true);
        adicionarAba(abas, grupo, "Minhas comunidades", MINHAS);
        adicionarAba(abas, grupo, "Solicitações", SOLICITACOES);
        if (ehAdministrador()) {
            adicionarAba(abas, grupo, "Aprovações", APROVACOES);
        }
        return abas;
    }

    private JToggleButton adicionarAba(JPanel abas, ButtonGroup grupo, String texto, String nome) {
        JToggleButton chip = Botoes.chip(texto);
        chip.addActionListener(e -> abrirAba(nome));
        grupo.add(chip);
        abas.add(chip);
        return chip;
    }

    private JPanel criarAbaExplorar() {
        campoBusca.putClientProperty("JTextField.placeholderText", "Buscar comunidade pelo nome");
        campoBusca.setMargin(new Insets(9, 14, 9, 14));
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltro(); }
        });
        JPanel campoComMargem = new JPanel(new BorderLayout());
        campoComMargem.setOpaque(false);
        campoComMargem.setBorder(new EmptyBorder(0, Tema.MARGEM_SOMBRA, 0, Tema.MARGEM_SOMBRA));
        campoComMargem.add(campoBusca, BorderLayout.CENTER);

        return new Pilha(0).adicionar(campoComMargem, 6).adicionar(listaExplorar, 0);
    }

    private JPanel criarAbaSolicitacoes() {
        campoNome.putClientProperty("JTextField.placeholderText", "Ex.: Divas Digitais");
        campoNome.setMargin(new Insets(8, 12, 8, 12));
        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        campoDescricao.setMargin(new Insets(8, 12, 8, 12));
        campoDescricao.setFont(Tema.fonte(Font.PLAIN, 14));
        JScrollPane rolagemDescricao = new JScrollPane(campoDescricao);
        rolagemDescricao.setBorder(BorderFactory.createLineBorder(Tema.BORDA));

        JLabel aviso = new JLabel("Sua solicitação será analisada por uma administradora antes de aparecer para as outras alunas.");
        aviso.setFont(Tema.fonte(Font.PLAIN, 13));
        aviso.setForeground(Tema.TEXTO_SUAVE);

        botaoEscolherFoto = Botoes.contorno("Escolher foto", Tema.PRIMARIA_ESCURA, Icones.imagem(16, Tema.PRIMARIA_ESCURA));
        botaoEscolherFoto.addActionListener(e -> escolherFoto());
        botaoRemoverFoto = Botoes.contorno("Remover", Tema.PRIMARIA_ESCURA);
        botaoRemoverFoto.addActionListener(e -> definirFoto(null));
        botaoRemoverFoto.setVisible(false);
        previaFoto.setOpaque(false);
        definirFoto(null);
        JLabel dicaFoto = new JLabel("Opcional. A imagem é recortada em círculo.");
        dicaFoto.setFont(Tema.fonte(Font.PLAIN, 13));
        dicaFoto.setForeground(Tema.TEXTO_SUAVE);
        JPanel linhaFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        linhaFoto.setOpaque(false);
        linhaFoto.add(previaFoto);
        linhaFoto.add(botaoEscolherFoto);
        linhaFoto.add(botaoRemoverFoto);
        linhaFoto.add(dicaFoto);

        botaoSolicitar = Botoes.primario("Solicitar comunidade", Icones.mais(16, Tema.BRANCO));
        botaoSolicitar.addActionListener(e -> solicitar());
        JPanel linhaBotao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        linhaBotao.setOpaque(false);
        linhaBotao.add(botaoSolicitar);

        CartaoArredondado cartao = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        cartao.setPreenchimento(16, 22);
        cartao.setLayout(new BorderLayout());
        Pilha campos = new Pilha(6);
        campos.adicionar(rotuloCampo("Nome da comunidade"), 4);
        campos.adicionar(campoNome, 12);
        campos.adicionar(rotuloCampo("Descrição"), 4);
        campos.adicionar(rolagemDescricao, 10);
        campos.adicionar(rotuloCampo("Foto da comunidade"), 4);
        campos.adicionar(linhaFoto, 10);
        campos.adicionar(aviso, 12);
        campos.adicionar(linhaBotao, 0);
        cartao.add(campos, BorderLayout.CENTER);

        JLabel titulo = new JLabel("Minhas solicitações");
        titulo.setFont(Tema.fonte(Font.BOLD, 17));
        titulo.setForeground(Tema.PRIMARIA_ESCURA);
        titulo.setBorder(new EmptyBorder(8, Tema.MARGEM_SOMBRA + 2, 0, 0));

        return new Pilha(0).adicionar(cartao, 4).adicionar(titulo, 6).adicionar(listaSolicitacoes, 0);
    }

    private JLabel rotuloCampo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fonte(Font.BOLD, 14));
        l.setForeground(Tema.PRIMARIA_ESCURA);
        return l;
    }

    private void abrirAba(String nome) {
        abaAtual = nome;
        JPanel painel = switch (nome) {
            case MINHAS -> painelMinhas;
            case SOLICITACOES -> painelSolicitacoes;
            case APROVACOES -> painelAprovacoes;
            default -> painelExplorar;
        };
        conteudo.removeAll();
        conteudo.add(painel, BorderLayout.CENTER);
        conteudo.revalidate();
        conteudo.repaint();
        SwingUtilities.invokeLater(() -> rolagem.getVerticalScrollBar().setValue(0));
        recarregar();
    }

    public void voltarAoTopo() {
        SwingUtilities.invokeLater(() -> rolagem.getVerticalScrollBar().setValue(0));
    }

    private void abrirChat(Comunidade c) {
        chatAberto = true;
        telas.show(this, TELA_CHAT);
        chat.abrir(c);
    }

    private void fecharChat() {
        chatAberto = false;
        telas.show(this, TELA_LISTA);
        recarregar();
    }

    public void pausar() {
        chat.pausar();
    }

    public void recarregar() {
        if (chatAberto) {
            chat.retomar();
            return;
        }
        int id = usuario.getIdPessoa();
        switch (abaAtual) {
            case EXPLORAR -> Tarefa.executar(() -> controller.listarAprovadas(id),
                    lista -> { todasExplorar = lista; aplicarFiltro(); }, e -> Mensagens.erro(this, e));
            case MINHAS -> Tarefa.executar(() -> controller.listarMinhasComunidades(id),
                    this::mostrarMinhas, e -> Mensagens.erro(this, e));
            case SOLICITACOES -> Tarefa.executar(() -> controller.listarMinhasSolicitacoes(id),
                    this::mostrarSolicitacoes, e -> Mensagens.erro(this, e));
            case APROVACOES -> Tarefa.executar(() -> controller.listarPendentes(usuario),
                    this::mostrarAprovacoes, e -> Mensagens.erro(this, e));
            default -> { }
        }
    }

    private void escolherFoto() {
        File arquivo = EscolherImagem.escolher(this);
        if (arquivo == null) {
            return;
        }
        botaoEscolherFoto.setEnabled(false);
        Tarefa.executar(() -> controller.prepararFoto(arquivo), bytes -> {
            botaoEscolherFoto.setEnabled(true);
            definirFoto(bytes);
        }, e -> {
            botaoEscolherFoto.setEnabled(true);
            Mensagens.erro(this, e);
        });
    }

    private void definirFoto(byte[] bytes) {
        fotoEscolhida = bytes;
        Color[] par = Tema.parMedalha(campoNome.getText());
        previaFoto.removeAll();
        previaFoto.add(new Medalha(52, par[0], par[1], Icones::grupo, bytes), BorderLayout.CENTER);
        previaFoto.revalidate();
        previaFoto.repaint();
        if (botaoRemoverFoto != null) {
            botaoRemoverFoto.setVisible(bytes != null);
        }
    }

    private void solicitar() {
        String nome = campoNome.getText();
        String descricao = campoDescricao.getText();
        byte[] foto = fotoEscolhida;
        botaoSolicitar.setEnabled(false);
        Tarefa.executar(() -> {
            controller.solicitarComunidade(nome, descricao, usuario.getIdPessoa(), foto);
            return null;
        }, v -> {
            campoNome.setText("");
            campoDescricao.setText("");
            definirFoto(null);
            botaoSolicitar.setEnabled(true);
            Mensagens.info(this, "Solicitação enviada! Assim que uma administradora aprovar, ela aparece para todas.");
            recarregar();
        }, e -> {
            botaoSolicitar.setEnabled(true);
            Mensagens.erro(this, e);
        });
    }

    private void agir(Runnable acao) {
        Tarefa.executar(() -> { acao.run(); return null; }, v -> recarregar(), e -> Mensagens.erro(this, e));
    }

    private void aplicarFiltro() {
        String busca = normalizar(campoBusca.getText());
        List<Comunidade> filtradas = new ArrayList<>();
        for (Comunidade c : todasExplorar) {
            if (busca.isEmpty() || normalizar(c.getNome()).contains(busca)) {
                filtradas.add(c);
            }
        }
        mostrarExplorar(filtradas);
    }

    public void mostrarExplorar(List<Comunidade> comunidades) {
        preencher(listaExplorar, comunidades, c -> new CartaoComunidade(c, metaMembros(c), acaoParticipacao(c)),
                "Nenhuma comunidade encontrada.");
    }

    public void mostrarMinhas(List<Comunidade> comunidades) {
        preencher(listaMinhas, comunidades, c -> new CartaoComunidade(c, metaMembros(c), acaoParticipacao(c)),
                "Você ainda não participa de nenhuma comunidade. Que tal explorar?");
    }

    public void mostrarSolicitacoes(List<Comunidade> comunidades) {
        preencher(listaSolicitacoes, comunidades, c -> new CartaoComunidade(c,
                        "Solicitada em " + c.getDataCriacao().format(DATA),
                        new Selo(c.getStatus().getRotulo(), Tema.cor(c.getStatus()))),
                "Você ainda não solicitou nenhuma comunidade.");
    }

    public void mostrarAprovacoes(List<Comunidade> comunidades) {
        preencher(listaAprovacoes, comunidades, c -> {
            JButton aprovar = Botoes.primario("Aprovar", Icones.check(16, Tema.BRANCO));
            aprovar.addActionListener(e -> agir(() -> controller.aprovar(usuario, c.getIdComunidade())));
            JButton reprovar = Botoes.contorno("Reprovar", Tema.REPROVADO);
            reprovar.addActionListener(e -> agir(() -> controller.reprovar(usuario, c.getIdComunidade())));
            JPanel botoes = new Pilha(8).adicionar(aprovar).adicionar(reprovar, 0);
            return new CartaoComunidade(c, "Solicitada por " + c.getNomeCriador() + " em "
                    + c.getDataCriacao().format(DATA_HORA), botoes);
        }, "Nenhuma solicitação pendente.");
    }

    private JComponent acaoParticipacao(Comunidade c) {
        JComponent base = acaoParticipacaoBase(c);
        if (!ehAdministrador()) {
            return base;
        }
        JButton excluir = Botoes.contorno("Excluir", Tema.REPROVADO);
        excluir.addActionListener(e -> {
            int resp = JOptionPane.showConfirmDialog(this,
                    "Excluir a comunidade \"" + c.getNome() + "\"?\nAs mensagens e participações também serão apagadas.",
                    "Excluir comunidade", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (resp == JOptionPane.YES_OPTION) {
                agir(() -> controller.excluir(usuario, c.getIdComunidade()));
            }
        });
        return new Pilha(8).adicionar(base, 8).adicionar(excluir, 0);
    }

    private JComponent acaoParticipacaoBase(Comunidade c) {
        int idPessoa = usuario.getIdPessoa();
        boolean criadora = c.getIdCriador() == idPessoa;
        if (!criadora && !c.isParticipando()) {
            JButton entrar = Botoes.primario("Entrar", null);
            entrar.addActionListener(e -> agir(() -> controller.entrar(c.getIdComunidade(), idPessoa)));
            return entrar;
        }
        JButton abrir = Botoes.primario("Abrir chat", Icones.balao(16, Tema.BRANCO));
        abrir.addActionListener(e -> abrirChat(c));
        Pilha acoes = new Pilha(8).adicionar(abrir, criadora ? 8 : 8);
        if (criadora) {
            acoes.adicionar(new Selo("Criada por você", Tema.PRIMARIA), 0);
        } else {
            JButton sair = Botoes.contorno("Sair", Tema.PRIMARIA_ESCURA);
            sair.addActionListener(e -> agir(() -> controller.sair(c.getIdComunidade(), idPessoa)));
            acoes.adicionar(sair, 0);
        }
        return acoes;
    }

    private String metaMembros(Comunidade c) {
        int n = c.getTotalMembros();
        return "Criada por " + c.getNomeCriador() + "  ·  " + n + (n == 1 ? " membro" : " membros");
    }

    private void preencher(ListaVertical destino, List<Comunidade> comunidades,
                           Function<Comunidade, CartaoComunidade> fabrica, String vazio) {
        List<CartaoComunidade> cartoes = new ArrayList<>();
        for (Comunidade c : comunidades) {
            cartoes.add(fabrica.apply(c));
        }
        destino.setItens(cartoes, vazio);
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
