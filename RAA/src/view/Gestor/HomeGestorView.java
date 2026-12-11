package view.Gestor;

import com.formdev.flatlaf.FlatClientProperties;
import model.Usuario;
import view.Aluno.LoginView;
import view.Aluno.LogoRedeLilas;
import view.Aluno.PainelEstatisticas;
import view.Comunicado.PainelComunicadosGestor;
import view.Comunidade.PainelComunidades;
import view.Voluntario.EstiloLilas;
import view.Voluntario.PainelPerfisVoluntarios;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Janela principal do gestor institucional.
 * Menu: Comunicados, Comunidade, Voluntários, Estatísticas e Meu perfil.
 */
public class HomeGestorView extends JFrame {

    private static final Color COR_SIDEBAR = new Color(88, 38, 110);
    private static final Color COR_MENU = new Color(110, 56, 133);
    private static final Color COR_ATIVO = new Color(124, 51, 207);
    private static final Color COR_SAIR = new Color(122, 35, 85);

    private final Usuario usuario;
    private JPanel centro;
    private PainelComunidades painelComunidades;

    private final List<JButton> botoesMenu = new ArrayList<>();
    private JButton btnComunicados;
    private JButton btnComunidade;
    private JButton btnVoluntarios;
    private JButton btnEstatisticas;
    private JButton btnPerfil;

    public HomeGestorView(Usuario usuario) {
        this.usuario = usuario;

        setTitle("Rede Lilás - Gestão institucional");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(montarSidebar(), BorderLayout.WEST);

        centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloLilas.FUNDO);
        add(centro, BorderLayout.CENTER);

        abrirComunicados();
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

        btnComunicados = criarBotaoMenu("Comunicados");
        btnComunidade = criarBotaoMenu("Comunidade");
        btnVoluntarios = criarBotaoMenu("Voluntários");
        btnEstatisticas = criarBotaoMenu("Estatísticas");
        btnPerfil = criarBotaoMenu("Meu perfil");

        btnComunicados.addActionListener(e -> abrirComunicados());
        btnComunidade.addActionListener(e -> abrirComunidade());
        btnVoluntarios.addActionListener(e -> abrirVoluntarios());
        btnEstatisticas.addActionListener(e -> abrirEstatisticas());
        btnPerfil.addActionListener(e -> abrirPerfil());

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
        if (painelComunidades != null && painel != painelComunidades) {
            painelComunidades.pausar();
        }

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

    public void abrirComunicados() {
        trocarTela(new PainelComunicadosGestor(usuario), btnComunicados);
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

    public void abrirEstatisticas() {
        trocarTela(new PainelEstatisticas(usuario), btnEstatisticas);
    }

    public void abrirPerfil() {
        trocarTela(new PainelPerfilGestor(usuario, this), btnPerfil);
    }

    public void abrirEditarPerfil() {
        trocarTela(new PainelEditarPerfilGestor(usuario, this), btnPerfil);
    }

    public void sair() {
        if (painelComunidades != null) {
            painelComunidades.pausar();
        }
        dispose();
        new LoginView().setVisible(true);
    }
}
