package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import model.Relato;
import model.Usuario;
import view.Componentes.Tema;
import view.Comunicado.PainelFeedComunicados;
import view.Comunidade.PainelComunidades;
import view.Voluntario.PainelPerfisVoluntarios;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class HomeView extends JFrame {

    private static final Color COR_SIDEBAR = new Color(91, 44, 111);
    private static final Color COR_SIDEBAR_ITEM = new Color(108, 54, 130);

    private JPanel centroPanel;
    private final Usuario usuario;
    private PainelComunidades painelComunidades;

    private JButton btnInicio;
    private JButton btnPublicarRelato;
    private JButton btnComunicados;
    private JButton btnComunidade;
    private JButton btnVoluntarios;
    private JButton btnEstatisticas;
    private JButton btnMeuPerfil;
    private JButton btnSair;

    public HomeView(Usuario usuario) {
        this.usuario = usuario;

        setTitle("Rede Lilás");
        setSize(1160, 760);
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
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 22, 16));

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        // Logo circular ao lado esquerdo do nome "Rede Lilás"
        JPanel cabecalhoLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        cabecalhoLogo.setOpaque(false);
        cabecalhoLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalhoLogo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        LogoRedeLilas logo = new LogoRedeLilas(46);
        JLabel titulo = new JLabel("Rede Lilás");
        titulo.setFont(Tema.fonte(Font.BOLD, 21));
        titulo.setForeground(Color.WHITE);

        cabecalhoLogo.add(logo);
        cabecalhoLogo.add(titulo);

        topo.add(cabecalhoLogo);
        topo.add(Box.createVerticalStrut(26));

        btnInicio = criarBotaoMenu("Início");
        btnPublicarRelato = criarBotaoMenu("Publicar relato");
        btnComunicados = criarBotaoMenu("Comunicados");
        btnComunidade = criarBotaoMenu("Comunidade");
        btnVoluntarios = criarBotaoMenu("Nossos voluntários");
        btnEstatisticas = criarBotaoMenu("Estatísticas");
        btnMeuPerfil = criarBotaoMenu("Meu perfil");

        JButton[] botoesNavegacao = {
                btnInicio,
                btnPublicarRelato,
                btnComunicados,
                btnComunidade,
                btnVoluntarios,
                btnEstatisticas,
                btnMeuPerfil
        };

        for (JButton btn : botoesNavegacao) {
            topo.add(btn);
            topo.add(Box.createVerticalStrut(10));
        }

        sidebar.add(topo, BorderLayout.NORTH);

        btnSair = criarBotaoMenu("Sair");
        btnSair.setBackground(new Color(120, 46, 98));
        sidebar.add(btnSair, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
    }

    private JButton criarBotaoMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMinimumSize(new Dimension(220, 44));
        btn.setPreferredSize(new Dimension(223, 44));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setBackground(COR_SIDEBAR_ITEM);
        btn.setForeground(Color.WHITE);
        btn.setFont(Tema.fonte(Font.PLAIN, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; borderWidth: 0; focusWidth: 0; margin: 0,18,0,18;");
        return btn;
    }

    private void criarCentro() {
        centroPanel = new JPanel(new BorderLayout());
        centroPanel.setBackground(Tema.FUNDO_APP);
        add(centroPanel, BorderLayout.CENTER);
    }

    public void abrirFeed() {
        trocarTela(new PainelFeedRelatos(usuario, this), btnInicio);
    }

    public void abrirPublicarRelato() {
        trocarTela(new PainelPublicarRelato(usuario, this), btnPublicarRelato);
    }

    public void abrirComunicados() {
        trocarTela(new PainelFeedComunicados(), btnComunicados);
    }

    public void abrirComunidade() {
        if (painelComunidades == null) {
            painelComunidades = new PainelComunidades(usuario);
        }
        trocarTela(painelComunidades, btnComunidade);
        painelComunidades.recarregar();
    }

    public void abrirVoluntarios() {
        trocarTela(new PainelPerfisVoluntarios(), btnVoluntarios);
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

        JButton[] todos = {
                btnInicio,
                btnPublicarRelato,
                btnComunicados,
                btnComunidade,
                btnVoluntarios,
                btnEstatisticas,
                btnMeuPerfil
        };
        for (JButton b : todos) {
            b.setBackground(COR_SIDEBAR_ITEM);
            b.setForeground(new Color(240, 230, 250));
            b.setFont(Tema.fonte(Font.PLAIN, 14));
        }

        if (botaoAtivo != null) {
            botaoAtivo.setBackground(Tema.PRIMARIA);
            botaoAtivo.setForeground(Color.WHITE);
            botaoAtivo.setFont(Tema.fonte(Font.BOLD, 14));
        }
    }

    private void configurarEventos() {
        btnInicio.addActionListener(e -> abrirFeed());
        btnPublicarRelato.addActionListener(e -> abrirPublicarRelato());
        btnComunicados.addActionListener(e -> abrirComunicados());
        btnComunidade.addActionListener(e -> abrirComunidade());
        btnVoluntarios.addActionListener(e -> abrirVoluntarios());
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
    public boolean ehGestor() {
        return usuario != null && "GESTOR".equalsIgnoreCase(usuario.getTipo());
    }
}