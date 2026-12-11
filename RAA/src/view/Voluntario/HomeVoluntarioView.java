package view.Voluntario;

import com.formdev.flatlaf.FlatClientProperties;
import model.Usuario;
import view.Componentes.Tema;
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

    private static final Color COR_SIDEBAR = new Color(91, 44, 111);
    private static final Color COR_MENU = new Color(108, 54, 130);
    private static final Color COR_ATIVO = Tema.PRIMARIA;
    private static final Color COR_TEXTO_MENU = new Color(240, 230, 250);
    private static final Color COR_SAIR = new Color(120, 46, 98);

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
        setSize(1160, 760);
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
        // Mesma barra lateral da tela do aluno: 255 de largura, botões de 44 com 10 de espaço
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 22, 16));

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        JPanel cabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        cabecalho.setOpaque(false);
        cabecalho.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalho.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel nome = new JLabel("Rede Lilás");
        nome.setFont(Tema.fonte(Font.BOLD, 21));
        nome.setForeground(Color.WHITE);

        cabecalho.add(new LogoRedeLilas(46));
        cabecalho.add(nome);

        topo.add(cabecalho);
        topo.add(Box.createVerticalStrut(26));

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

        for (JButton botao : botoesMenu) {
            topo.add(botao);
            topo.add(Box.createVerticalStrut(10));
        }

        JButton btnSair = criarBotaoMenu("Sair");
        btnSair.setBackground(COR_SAIR);
        btnSair.setForeground(Color.WHITE);
        botoesMenu.remove(btnSair);
        btnSair.addActionListener(e -> sair());

        sidebar.add(topo, BorderLayout.NORTH);
        sidebar.add(btnSair, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton criarBotaoMenu(String texto) {
        JButton botao = new JButton(texto);
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMinimumSize(new Dimension(220, 44));
        botao.setPreferredSize(new Dimension(223, 44));
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        botao.setBackground(COR_MENU);
        botao.setForeground(COR_TEXTO_MENU);
        botao.setFont(Tema.fonte(Font.PLAIN, 14));
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; borderWidth: 0; focusWidth: 0; margin: 0,18,0,18;");
        botoesMenu.add(botao);
        return botao;
    }

    private void trocarTela(JPanel painel, JButton botaoAtivo) {
        for (JButton botao : botoesMenu) {
            botao.setBackground(COR_MENU);
            botao.setForeground(COR_TEXTO_MENU);
            botao.setFont(Tema.fonte(Font.PLAIN, 14));
        }
        if (botaoAtivo != null) {
            botaoAtivo.setBackground(COR_ATIVO);
            botaoAtivo.setForeground(Color.WHITE);
            botaoAtivo.setFont(Tema.fonte(Font.BOLD, 14));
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