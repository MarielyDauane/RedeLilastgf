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

public class HomeVoluntarioView extends JFrame {

    private static final Color COR_SIDEBAR = new Color(91, 44, 111);
    private static final Color COR_MENU = new Color(110, 58, 132);
    private static final Color COR_ATIVO = new Color(124, 58, 237);
    private static final Color COR_FUNDO = new Color(248, 243, 252);

    private final Usuario usuario;
    private JPanel centro;
    private JButton btnPerfil;
    private JButton btnRelatos;
    private JButton btnComunicados;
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
        centro.setBackground(COR_FUNDO);
        add(centro, BorderLayout.CENTER);

        abrirPerfil();
    }

    private JPanel montarSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(28, 16, 20, 16));

        LogoRedeLilas logo = new LogoRedeLilas(90);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nome = new JLabel("Rede Lilás");
        nome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nome.setForeground(Color.WHITE);
        nome.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnPerfil = criarBotaoMenu("Meu perfil");
        btnRelatos = criarBotaoMenu("Relatos");
        btnComunicados = criarBotaoMenu("Comunicados");
        btnEstatisticas = criarBotaoMenu("Estatísticas");
        btnPublicar = criarBotaoMenu("Publicar comunicado");

        btnPerfil.addActionListener(e -> abrirPerfil());
        btnRelatos.addActionListener(e -> abrirRelatos());
        btnComunicados.addActionListener(e -> abrirComunicados());
        btnEstatisticas.addActionListener(e -> abrirEstatisticas());
        btnPublicar.addActionListener(e -> abrirPublicarComunicado());

        JButton btnSair = criarBotaoMenu("Sair");
        btnSair.setBackground(new Color(140, 40, 90));
        btnSair.addActionListener(e -> sair());

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(nome);
        sidebar.add(Box.createVerticalStrut(30));
        sidebar.add(btnPerfil);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnRelatos);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnComunicados);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnEstatisticas);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnPublicar);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnSair);

        return sidebar;
    }

    private JButton criarBotaoMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(COR_MENU);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 14; borderWidth: 0; focusWidth: 0;");
        return btn;
    }

    private void trocarTela(JPanel painel, JButton botaoAtivo) {
        btnPerfil.setBackground(COR_MENU);
        btnRelatos.setBackground(COR_MENU);
        btnComunicados.setBackground(COR_MENU);
        btnEstatisticas.setBackground(COR_MENU);
        btnPublicar.setBackground(COR_MENU);
        if (botaoAtivo != null) {
            botaoAtivo.setBackground(COR_ATIVO);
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
