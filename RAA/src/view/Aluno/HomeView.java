package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import model.Relato;
import model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class HomeView extends JFrame {

    private static final Color COR_SIDEBAR = new Color(91, 44, 111);
    private static final Color COR_SIDEBAR_ITEM = new Color(108, 54, 130);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_FUNDO = new Color(248, 243, 252);

    private JPanel centroPanel;
    private final Usuario usuario;

    private JButton btnInicio;
    private JButton btnPublicarRelato;
    private JButton btnEstatisticas;
    private JButton btnMeuPerfil;
    private JButton btnSair;

    public HomeView(Usuario usuario) {
        this.usuario = usuario;

        setTitle("Rede Lilás");
        setSize(1140, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        criarMenu();
        criarCentro();
        configurarEventos();

        // Fluxo: Login -> Feed de Relatos (Início)
        abrirFeed();
    }

    private void criarMenu() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(26, 18, 24, 18));

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        // Emblema circular da marca
        JPanel logoCirculo = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(233, 213, 255));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoCirculo.setOpaque(false);
        logoCirculo.setPreferredSize(new Dimension(76, 76));
        logoCirculo.setMaximumSize(new Dimension(76, 76));
        logoCirculo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconeLogo = new JLabel("💜");
        iconeLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        logoCirculo.add(iconeLogo);

        JLabel titulo = new JLabel("Rede Lilás");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 21));
        titulo.setForeground(Color.WHITE);

        topo.add(logoCirculo);
        topo.add(Box.createVerticalStrut(10));
        topo.add(titulo);
        topo.add(Box.createVerticalStrut(28));

        btnInicio = criarBotaoMenu("🏠  Início");
        btnPublicarRelato = criarBotaoMenu("📝  Publicar relato");
        btnEstatisticas = criarBotaoMenu("📊  Estatísticas");
        btnMeuPerfil = criarBotaoMenu("👤  Meu perfil");

        JButton[] botoesNavegacao = {
                btnInicio,
                btnPublicarRelato,
                btnEstatisticas,
                btnMeuPerfil
        };

        for (JButton btn : botoesNavegacao) {
            topo.add(btn);
            topo.add(Box.createVerticalStrut(8));
        }

        sidebar.add(topo, BorderLayout.NORTH);

        btnSair = criarBotaoMenu("🚪  Sair");
        btnSair.setBackground(new Color(120, 46, 98));
        sidebar.add(btnSair, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
    }

    private JButton criarBotaoMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(198, 42));
        btn.setBackground(COR_SIDEBAR_ITEM);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; borderWidth: 0; focusWidth: 0; margin: 0,14,0,14;");
        return btn;
    }

    private void criarCentro() {
        centroPanel = new JPanel(new BorderLayout());
        centroPanel.setBackground(COR_FUNDO);
        add(centroPanel, BorderLayout.CENTER);
    }

    public void abrirFeed() {
        trocarTela(new PainelFeedRelatos(usuario, this), btnInicio);
    }

    public void abrirPublicarRelato() {
        trocarTela(new PainelPublicarRelato(usuario, this), btnPublicarRelato);
    }

    public void abrirComentarios(Relato relato) {
        trocarTela(new PainelComentarios(usuario, relato, this), btnInicio);
    }

    public void abrirPerfil() {
        trocarTela(new PainelPerfil(usuario, this), btnMeuPerfil);
    }

    public void abrirEditarPerfil() {
        trocarTela(new PainelEditarPerfil(usuario, this), btnMeuPerfil);
    }

    private void trocarTela(JPanel novoPainel, JButton botaoAtivo) {
        centroPanel.removeAll();
        centroPanel.add(novoPainel, BorderLayout.CENTER);
        centroPanel.revalidate();
        centroPanel.repaint();

        JButton[] todos = {btnInicio, btnPublicarRelato, btnEstatisticas, btnMeuPerfil};
        for (JButton b : todos) {
            b.setBackground(COR_SIDEBAR_ITEM);
            b.setForeground(new Color(240, 230, 250));
            b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }

        if (botaoAtivo != null) {
            botaoAtivo.setBackground(COR_PRIMARIA);
            botaoAtivo.setForeground(Color.WHITE);
            botaoAtivo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }
    }

    private void configurarEventos() {
        btnInicio.addActionListener(e -> abrirFeed());
        btnPublicarRelato.addActionListener(e -> abrirPublicarRelato());
        btnEstatisticas.addActionListener(e ->
                trocarTela(new PainelEstatisticas(usuario), btnEstatisticas));
        btnMeuPerfil.addActionListener(e -> abrirPerfil());

        btnSair.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });
    }
}