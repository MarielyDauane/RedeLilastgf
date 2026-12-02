package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import model.Relato;
import model.Usuario;
import view.Comunidade.PainelComunidades;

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
    private PainelComunidades painelComunidades;

    private JButton btnInicio;
    private JButton btnPublicarRelato;
    private JButton btnComunidade;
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

        LogoRedeLilas logo = new LogoRedeLilas(96);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titulo = new JLabel("Rede Lilás");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 21));
        titulo.setForeground(Color.WHITE);

        topo.add(logo);
        topo.add(Box.createVerticalStrut(10));
        topo.add(titulo);
        topo.add(Box.createVerticalStrut(28));

        btnInicio = criarBotaoMenu("Início");
        btnPublicarRelato = criarBotaoMenu("Publicar relato");
        btnComunidade = criarBotaoMenu("Comunidade");
        btnEstatisticas = criarBotaoMenu("Estatísticas");
        btnMeuPerfil = criarBotaoMenu("Meu perfil");

        JButton[] botoesNavegacao = {
                btnInicio,
                btnPublicarRelato,
                btnComunidade,
                btnEstatisticas,
                btnMeuPerfil
        };

        for (JButton btn : botoesNavegacao) {
            topo.add(btn);
            topo.add(Box.createVerticalStrut(8));
        }

        sidebar.add(topo, BorderLayout.NORTH);

        btnSair = criarBotaoMenu("Sair");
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
                "arc: 14; borderWidth: 0; focusWidth: 0; margin: 0,16,0,16;");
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

    public void abrirComunidade() {
        if (painelComunidades == null) {
            painelComunidades = new PainelComunidades(usuario);
        }
        trocarTela(painelComunidades, btnComunidade);
        painelComunidades.recarregar();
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
        if (painelComunidades != null && novoPainel != painelComunidades) {
            painelComunidades.pausar();
        }

        centroPanel.removeAll();
        centroPanel.add(novoPainel, BorderLayout.CENTER);
        centroPanel.revalidate();
        centroPanel.repaint();

        JButton[] todos = {btnInicio, btnPublicarRelato, btnComunidade, btnEstatisticas, btnMeuPerfil};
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
        btnComunidade.addActionListener(e -> abrirComunidade());
        btnEstatisticas.addActionListener(e ->
                trocarTela(new PainelEstatisticas(usuario), btnEstatisticas));
        btnMeuPerfil.addActionListener(e -> abrirPerfil());

        btnSair.addActionListener(e -> {
            if (painelComunidades != null) {
                painelComunidades.pausar();
            }
            dispose();
            new LoginView().setVisible(true);
        });
    }
}