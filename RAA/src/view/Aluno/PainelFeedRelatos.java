package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.RelatoController;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PainelFeedRelatos extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    private final Usuario usuario;
    private final HomeView homeView;
    private final RelatoController relatoController = new RelatoController();

    private JTextField txtBusca;
    private JPanel painelListaRelatos;
    private String categoriaSelecionada = "TODAS";
    private List<Relato> listaRelatos = new ArrayList<>();

    public PainelFeedRelatos(Usuario usuario, HomeView homeView) {
        this.usuario = usuario;
        this.homeView = homeView;

        setLayout(new BorderLayout(0, 14));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        montarTopo();
        montarLista();
        carregarRelatos();
    }

    private void montarTopo() {
        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        // Linha 1: Título + Busca + Botão Compartilhe seu relato
        JPanel linhaHeader = new JPanel(new BorderLayout(14, 0));
        linhaHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("🏠 Feed de relatos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(COR_TEXTO_TITULO);

        JPanel direitaHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direitaHeader.setOpaque(false);

        txtBusca = new JTextField();
        txtBusca.setPreferredSize(new Dimension(240, 38));
        txtBusca.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBusca.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar por palavras-chave...");
        txtBusca.putClientProperty(FlatClientProperties.STYLE,
                "arc: 18; background: #FFFFFF; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,12,0,12;");
        txtBusca.addActionListener(e -> atualizarCards());

        JButton btnCompartilhar = new JButton("Compartilhe seu relato ✎");
        btnCompartilhar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCompartilhar.setBackground(COR_PRIMARIA);
        btnCompartilhar.setForeground(Color.WHITE);
        btnCompartilhar.setPreferredSize(new Dimension(195, 38));
        btnCompartilhar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCompartilhar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnCompartilhar.addActionListener(e -> homeView.abrirPublicarRelato());

        direitaHeader.add(txtBusca);
        direitaHeader.add(btnCompartilhar);

        linhaHeader.add(lblTitulo, BorderLayout.WEST);
        linhaHeader.add(direitaHeader, BorderLayout.EAST);

        // Linha 2: Banner acolhedor
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        banner.setBackground(new Color(237, 226, 252));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        banner.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");

        JLabel lblBanner = new JLabel("💜 Você não está sozinha. Aqui, todas as histórias merecem ser ouvidas.");
        lblBanner.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBanner.setForeground(COR_TEXTO_TITULO);
        banner.add(lblBanner);

        // Linha 3: Pílulas de filtro por categoria
        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraFiltros.setOpaque(false);

        String[][] filtros = {
                {"TODAS", "Todas"},
                {"ASSEDIO_MORAL", "Assédio Moral"},
                {"ASSEDIO_SEXUAL", "Assédio Sexual"},
                {"DISCRIMINACAO", "Discriminação"},
                {"OPRESSAO", "Opressão"},
                {"OUTRO", "Outros"}
        };

        List<JButton> botoesFiltro = new ArrayList<>();
        for (String[] f : filtros) {
            JButton btn = new JButton(f[1]);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 16; borderWidth: 0; focusWidth: 0; margin: 5,14,5,14;");

            if (f[0].equals("TODAS")) {
                btn.setBackground(COR_PRIMARIA);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(COR_TEXTO_TITULO);
            }

            btn.addActionListener(e -> {
                categoriaSelecionada = f[0];
                for (JButton b : botoesFiltro) {
                    b.setBackground(Color.WHITE);
                    b.setForeground(COR_TEXTO_TITULO);
                }
                btn.setBackground(COR_PRIMARIA);
                btn.setForeground(Color.WHITE);
                atualizarCards();
            });

            botoesFiltro.add(btn);
            barraFiltros.add(btn);
        }

        topo.add(linhaHeader);
        topo.add(Box.createVerticalStrut(12));
        topo.add(banner);
        topo.add(Box.createVerticalStrut(12));
        topo.add(barraFiltros);

        add(topo, BorderLayout.NORTH);
    }

    private void montarLista() {
        painelListaRelatos = new JPanel();
        painelListaRelatos.setLayout(new BoxLayout(painelListaRelatos, BoxLayout.Y_AXIS));
        painelListaRelatos.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(painelListaRelatos);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    private void carregarRelatos() {
        try {
            List<Relato> doBanco = relatoController.mostrarRelatos();
            if (doBanco != null && !doBanco.isEmpty()) {
                listaRelatos = doBanco;
                atualizarCards();
                return;
            }
        } catch (Exception ignored) {
        }

        // Dados simulados (combinando GerenciadorRelatos + exemplos do mockup para visualização offline)
        listaRelatos = new ArrayList<>();
        for (Relato r : GerenciadorRelatos.relatos) {
            if (r.getStatus() == StatusRelato.APROVADO) {
                listaRelatos.add(r);
            }
        }

        if (listaRelatos.isEmpty()) {
            Relato r1 = new Relato();
            r1.setIdRelato(1);
            r1.setTitulo("Cansaço emocional no semestre");
            r1.setDescricao("Às vezes eu sinto que faço tudo sozinha no laboratório e ninguém valoriza... é cansativo demais.");
            r1.setCategoria(CategoriaRelato.OPRESSAO);
            r1.setLocal("Campus II - Folha 17");
            r1.setData(LocalDate.now().minusDays(2));
            r1.setUsuarioAnonimo(true);
            r1.setStatus(StatusRelato.APROVADO);

            Relato r2 = new Relato();
            r2.setIdRelato(2);
            r2.setTitulo("Superação após apoio da rede");
            r2.setDescricao("Eu consegui! Depois de muito esforço e do acolhimento que recebi aqui, finalmente estou bem. 💜");
            r2.setCategoria(CategoriaRelato.OUTRO);
            r2.setLocal("Campus I - Folha 31");
            r2.setData(LocalDate.now().minusDays(3));
            r2.setUsuarioAnonimo(false);
            Aluno a2 = new Aluno();
            a2.setNome("Flor de Julho");
            r2.setAutor(a2);
            r2.setStatus(StatusRelato.APROVADO);

            listaRelatos.add(r1);
            listaRelatos.add(r2);
        }

        atualizarCards();
    }

    private void atualizarCards() {
        painelListaRelatos.removeAll();
        String termo = txtBusca.getText() != null ? txtBusca.getText().trim().toLowerCase() : "";

        for (Relato r : listaRelatos) {
            boolean bateCategoria = categoriaSelecionada.equals("TODAS")
                    || (r.getCategoria() != null && r.getCategoria().name().equals(categoriaSelecionada));

            boolean bateBusca = termo.isEmpty()
                    || (r.getDescricao() != null && r.getDescricao().toLowerCase().contains(termo))
                    || (r.getTitulo() != null && r.getTitulo().toLowerCase().contains(termo));

            if (bateCategoria && bateBusca) {
                painelListaRelatos.add(criarCardRelato(r));
                painelListaRelatos.add(Box.createVerticalStrut(12));
            }
        }

        if (painelListaRelatos.getComponentCount() == 0) {
            JLabel vazio = new JLabel("Nenhum relato encontrado para este filtro.");
            vazio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            vazio.setForeground(COR_TEXTO_SEC);
            painelListaRelatos.add(vazio);
        }

        painelListaRelatos.revalidate();
        painelListaRelatos.repaint();
    }

    private JPanel criarCardRelato(Relato relato) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));
        card.setBorder(new EmptyBorder(18, 22, 16, 22));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20;");

        // Topo do Card: Avatar + Nome + Data | Tag Categoria
        JPanel topoCard = new JPanel(new BorderLayout());
        topoCard.setOpaque(false);

        String nomeExibicao = relato.isUsuarioAnonimo() || relato.getAutor() == null
                ? "Usuária Anônima"
                : relato.getAutor().getNome();

        JLabel lblAutor = new JLabel("👤  " + nomeExibicao + "  •  " + relato.getData());
        lblAutor.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAutor.setForeground(COR_TEXTO_TITULO);

        JLabel tagCat = new JLabel(relato.getCategoria() != null ? relato.getCategoria().name().replace("_", " ") : "GERAL");
        tagCat.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tagCat.setForeground(COR_PRIMARIA);
        tagCat.setOpaque(true);
        tagCat.setBackground(new Color(243, 232, 255));
        tagCat.setBorder(new EmptyBorder(4, 10, 4, 10));

        topoCard.add(lblAutor, BorderLayout.WEST);
        topoCard.add(tagCat, BorderLayout.EAST);

        // Corpo do Card
        JTextArea txtCorpo = new JTextArea(relato.getDescricao());
        txtCorpo.setEditable(false);
        txtCorpo.setLineWrap(true);
        txtCorpo.setWrapStyleWord(true);
        txtCorpo.setOpaque(false);
        txtCorpo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtCorpo.setForeground(new Color(55, 45, 70));

        // Rodapé do Card: Curtir + Comentar + Local
        JPanel rodapeCard = new JPanel(new BorderLayout());
        rodapeCard.setOpaque(false);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        acoes.setOpaque(false);

        JButton btnCurtir = new JButton("♡  Apoiar");
        btnCurtir.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCurtir.setForeground(COR_TEXTO_SEC);
        btnCurtir.setContentAreaFilled(false);
        btnCurtir.setBorderPainted(false);
        btnCurtir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCurtir.addActionListener(e -> {
            btnCurtir.setText("💜  Apoiado");
            btnCurtir.setForeground(COR_PRIMARIA);
        });

        JButton btnComentar = new JButton("💬  Comentar");
        btnComentar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnComentar.setForeground(COR_TEXTO_SEC);
        btnComentar.setContentAreaFilled(false);
        btnComentar.setBorderPainted(false);
        btnComentar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnComentar.addActionListener(e -> homeView.abrirComentarios(relato));

        acoes.add(btnCurtir);
        acoes.add(btnComentar);

        JLabel lblLocal = new JLabel("📍 " + (relato.getLocal() != null ? relato.getLocal() : "UNIFESSPA"));
        lblLocal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLocal.setForeground(COR_TEXTO_SEC);

        rodapeCard.add(acoes, BorderLayout.WEST);
        rodapeCard.add(lblLocal, BorderLayout.EAST);

        card.add(topoCard, BorderLayout.NORTH);
        card.add(txtCorpo, BorderLayout.CENTER);
        card.add(rodapeCard, BorderLayout.SOUTH);

        return card;
    }
}