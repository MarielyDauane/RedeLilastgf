package view.Voluntario;

import com.formdev.flatlaf.FlatClientProperties;
import model.Usuario;
import view.Aluno.LoginView;
import view.Aluno.LogoRedeLilas;
import view.Aluno.PainelEstatisticas;
import view.Comunicado.PainelFeedComunicados;
import view.Comunicado.PainelPublicarComunicado;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HomeVoluntarioView extends JFrame {

    private static final Color COR_SIDEBAR = new Color(88, 38, 110);
    private static final Color COR_MENU = new Color(110, 56, 133);
    private static final Color COR_ATIVO = new Color(124, 51, 207);
    private static final Color COR_SAIR = new Color(122, 35, 85);

    private final Usuario usuario;
    private JPanel centro;

    private final List<JButton> botoesMenu = new ArrayList<>();
    private JButton btnPerfil;
    private JButton btnRelatos;
    private JButton btnComunicados;
    private JButton btnVoluntarios;
    private JButton btnEstatisticas;
    private JButton btnPublicar;

    public HomeVoluntarioView(Usuario usuario) {
        this.usuario = usuario;

        setTitle("Rede Lilás");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(montarSidebar(), BorderLayout.WEST);

        centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloLilas.FUNDO);
        add(centro, BorderLayout.CENTER);

        abrirPerfil();
    }

    private JPanel montarSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(22, 12, 18, 12));

        JPanel cabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cabecalho.setOpaque(false);
        cabecalho.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        cabecalho.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nome = new JLabel("Rede Lilás");
        nome.setFont(EstiloLilas.fonte(Font.BOLD, 20));
        nome.setForeground(Color.WHITE);

        cabecalho.add(new LogoRedeLilas(40));
        cabecalho.add(nome);

        btnPerfil = criarBotaoMenu("Meu perfil");
        btnRelatos = criarBotaoMenu("Relatos");
        btnComunicados = criarBotaoMenu("Comunicados");
        btnVoluntarios = criarBotaoMenu("Voluntários");
        btnEstatisticas = criarBotaoMenu("Estatísticas");
        btnPublicar = criarBotaoMenu("Publicar comunicado");

        btnPerfil.addActionListener(e -> abrirPerfil());
        btnRelatos.addActionListener(e -> abrirRelatos());
        btnComunicados.addActionListener(e -> abrirComunicados());
        btnVoluntarios.addActionListener(e -> abrirVoluntarios());
        btnEstatisticas.addActionListener(e -> abrirEstatisticas());
        btnPublicar.addActionListener(e -> abrirPublicarComunicado());

        JButton btnSair = criarBotaoMenu("Sair");
        btnSair.setBackground(COR_SAIR);
        botoesMenu.remove(btnSair);
        btnSair.addActionListener(e -> sair());

        sidebar.add(cabecalho);
        sidebar.add(Box.createVerticalStrut(26));
        for (JButton botao : botoesMenu) {
            sidebar.add(botao);
            sidebar.add(Box.createVerticalStrut(8));
        }
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnSair);

        return sidebar;
    }

    private JButton criarBotaoMenu(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(EstiloLilas.fonte(Font.PLAIN, 13));
        botao.setForeground(Color.WHITE);
        botao.setBackground(COR_MENU);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botao.setPreferredSize(new Dimension(0, 40));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setFocusPainted(false);
        botao.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; borderWidth: 0; focusWidth: 0; margin: 0,14,0,14; "
                        + "hoverBackground: #7A3E94; pressedBackground: #7A3E94;");
        botoesMenu.add(botao);
        return botao;
    }

    private void trocarTela(JPanel painel, JButton botaoAtivo) {
        for (JButton botao : botoesMenu) {
            botao.setBackground(COR_MENU);
            botao.setFont(EstiloLilas.fonte(Font.PLAIN, 13));
        }
        if (botaoAtivo != null) {
            botaoAtivo.setBackground(COR_ATIVO);
            botaoAtivo.setFont(EstiloLilas.fonte(Font.BOLD, 13));
        }

        centro.removeAll();
        centro.add(painel, BorderLayout.CENTER);
        centro.revalidate();
        centro.repaint();
    }

    public void abrirPerfil() {
        trocarTela(new PainelPerfilVoluntario(usuario, this), btnPerfil);
    }

    public void abrirEditarPerfil() {
        trocarTela(new PainelEditarPerfilVoluntario(usuario, this), btnPerfil);
    }

    public void abrirRelatos() {
        trocarTela(new PainelRelatosVoluntario(), btnRelatos);
    }

    public void abrirComunicados() {
        trocarTela(new PainelFeedComunicados(), btnComunicados);
    }

    public void abrirVoluntarios() {
        trocarTela(new PainelPerfisVoluntarios(), btnVoluntarios);
    }

    public void abrirEstatisticas() {
        trocarTela(new PainelEstatisticas(usuario), btnEstatisticas);
    }

    public void abrirPublicarComunicado() {
        trocarTela(new PainelPublicarComunicado(usuario, this), btnPublicar);
    }

    public void sair() {
        dispose();
        new LoginView().setVisible(true);
    }
}