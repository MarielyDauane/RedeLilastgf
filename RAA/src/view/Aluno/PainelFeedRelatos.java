package view.Aluno;

import controller.RelatoController;
import model.Relato;
import model.StatusRelato;
import model.Usuario;
import view.Componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class PainelFeedRelatos extends JPanel {

    private final Usuario usuario;
    private final HomeView homeView;
    private final RelatoController relatoController = new RelatoController();

    private final JTextField campoBusca = new JTextField();
    private final ListaVertical listaRelatosPanel = new ListaVertical();
    private String categoriaSelecionada = "TODAS";
    private List<Relato> listaRelatos = new ArrayList<>();

    public PainelFeedRelatos(Usuario usuario, HomeView homeView) {
        this.usuario = usuario;
        this.homeView = homeView;

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO_APP);

        montarPagina();
        carregarRelatos();
    }

    private void montarPagina() {
        Pilha pagina = new Pilha(0);

        pagina.adicionar(LogoRedeLilas.criarBannerHorizontal(
                "Feed de relatos",
                "Você não está sozinha. Aqui, todas as histórias merecem ser ouvidas.",
                Icones.balao(24, Color.WHITE)
        ), 8);

        JPanel barraAcoes = new JPanel(new BorderLayout(12, 0));
        barraAcoes.setOpaque(false);
        barraAcoes.setBorder(new EmptyBorder(0, Tema.MARGEM_SOMBRA, 0, Tema.MARGEM_SOMBRA));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();

        String[][] filtros = {
                {"TODAS", "Todas"},
                {"ASSEDIO_MORAL", "Assédio Moral"},
                {"ASSEDIO_SEXUAL", "Assédio Sexual"},
                {"DISCRIMINACAO", "Discriminação"},
                {"OPRESSAO", "Opressão"},
                {"OUTRO", "Outros"}
        };

        for (String[] f : filtros) {
            JToggleButton chip = Botoes.chip(f[1]);
            if (f[0].equals("TODAS")) chip.setSelected(true);
            chip.addActionListener(e -> {
                categoriaSelecionada = f[0];
                atualizarCards();
            });
            grupo.add(chip);
            chips.add(chip);
        }

        JButton btnCompartilhar = Botoes.primario("Compartilhar relato", Icones.mais(16, Tema.BRANCO));
        btnCompartilhar.addActionListener(e -> homeView.abrirPublicarRelato());

        barraAcoes.add(chips, BorderLayout.CENTER);
        if (!homeView.ehGestor()) {
            barraAcoes.add(btnCompartilhar, BorderLayout.EAST);
        }
        pagina.adicionar(barraAcoes, 8);

        campoBusca.putClientProperty("JTextField.placeholderText", "Buscar relatos por palavra-chave ou título");
        campoBusca.setMargin(new Insets(9, 14, 9, 14));
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { atualizarCards(); }
            @Override public void removeUpdate(DocumentEvent e) { atualizarCards(); }
            @Override public void changedUpdate(DocumentEvent e) { atualizarCards(); }
        });

        JPanel campoComMargem = new JPanel(new BorderLayout());
        campoComMargem.setOpaque(false);
        campoComMargem.setBorder(new EmptyBorder(0, Tema.MARGEM_SOMBRA, 0, Tema.MARGEM_SOMBRA));
        campoComMargem.add(campoBusca, BorderLayout.CENTER);

        pagina.adicionar(campoComMargem, 8);
        pagina.adicionar(listaRelatosPanel, 0);

        PainelRolavel corpo = new PainelRolavel(new BorderLayout());
        corpo.setOpaque(false);
        corpo.setBorder(new EmptyBorder(22, 28, 16, 20));
        corpo.add(pagina, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(corpo);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(28);

        add(rolagem, BorderLayout.CENTER);
    }

    private void carregarRelatos() {
        try {
            List<Relato> doBanco = relatoController.mostrarRelatos();
            listaRelatos = (doBanco != null) ? doBanco : new ArrayList<>();
            atualizarCards();
        } catch (Exception e) {
            listaRelatos = new ArrayList<>();
            atualizarCards();
            JOptionPane.showMessageDialog(this, "Erro ao carregar relatos do banco: " + e.getMessage());
        }
    }

    private void atualizarCards() {
        String termo = normalizar(campoBusca.getText());
        List<CartaoArredondado> cartoes = new ArrayList<>();

        for (Relato r : listaRelatos) {
            if (r.getStatus() != StatusRelato.APROVADO) {
                continue;
            }

            boolean bateCategoria = categoriaSelecionada.equals("TODAS")
                    || (r.getCategoria() != null && r.getCategoria().name().equals(categoriaSelecionada));

            boolean bateBusca = termo.isEmpty()
                    || normalizar(r.getDescricao()).contains(termo)
                    || normalizar(r.getTitulo()).contains(termo);

            if (bateCategoria && bateBusca) {
                cartoes.add(criarCardRelato(r));
            }
        }

        listaRelatosPanel.setItens(cartoes, "Nenhum relato aprovado encontrado para este filtro.");
    }

    private CartaoArredondado criarCardRelato(Relato relato) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        card.setPreenchimento(18, 22);
        card.setLayout(new BorderLayout(16, 0));

        String nomeExibicao = relato.isUsuarioAnonimo() || relato.getAutor() == null
                ? "Usuária Anônima"
                : relato.getAutor().getNome();

        Color[] par = Tema.parMedalha(nomeExibicao);
        JPanel badge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, par[0], getWidth(), getHeight(), par[1]));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(52, 52));
        badge.add(new JLabel(Icones.balao(24, Color.WHITE)));

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(badge, BorderLayout.NORTH);

        JLabel lblTitulo = new JLabel(relato.getTitulo() != null && !relato.getTitulo().isBlank()
                ? relato.getTitulo() : "Relato");
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 17));
        lblTitulo.setForeground(Tema.PRIMARIA_ESCURA);

        String dataStr = relato.getData() != null ? relato.getData().toString() : "";
        String localStr = relato.getLocal() != null ? relato.getLocal() : "UNIFESSPA";
        JLabel lblMeta = new JLabel(nomeExibicao + "  ·  " + dataStr + "  ·  " + localStr);
        lblMeta.setFont(Tema.fonte(Font.PLAIN, 13));
        lblMeta.setForeground(Tema.TEXTO_SUAVE);

        TextoQuebrado descricao = new TextoQuebrado(relato.getDescricao());
        descricao.setFont(Tema.fonte(Font.PLAIN, 14));
        descricao.setForeground(Tema.TEXTO);

        Pilha centro = new Pilha(4);
        centro.adicionar(lblTitulo, 2);
        centro.adicionar(lblMeta, 8);
        centro.adicionar(descricao, 0);

        String catTexto = relato.getCategoria() != null
                ? relato.getCategoria().name().replace("_", " ")
                : "GERAL";
        Selo seloCategoria = new Selo(catTexto, Tema.PRIMARIA);

        JButton btnComentar = Botoes.contorno("Comentar", Tema.PRIMARIA_ESCURA, Icones.balao(15, Tema.PRIMARIA_ESCURA));
        btnComentar.addActionListener(e -> homeView.abrirComentarios(relato));

        Pilha direita = new Pilha(8).adicionar(seloCategoria, 8).adicionar(btnComentar, 0);

        card.add(esquerda, BorderLayout.WEST);
        card.add(centro, BorderLayout.CENTER);
        card.add(direita, BorderLayout.EAST);

        return card;
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}