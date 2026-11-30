package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import controller.UsuarioController;
import model.Usuario;
import view.Adm.JanelaAdministrador;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginView extends JFrame {

    private static final Color COR_SIDEBAR = new Color(91, 44, 111);
    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    private final UsuarioController controller = new UsuarioController();

    private JTextField txtEmail;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JButton btnCriarConta;

    public LoginView() {
        configurarJanela();
        inicializarComponentes();
        montarTela();
        configurarEventos();
    }

    private void configurarJanela() {
        setTitle("Login - Rede Lilás");
        setSize(950, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicializarComponentes() {
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(320, 40));
        txtEmail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "seu.email@unifesspa.edu.br");
        txtEmail.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,12,0,12;");

        txtSenha = new JPasswordField();
        txtSenha.setPreferredSize(new Dimension(320, 40));
        txtSenha.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSenha.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Digite sua senha");
        txtSenha.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; showRevealButton: true; margin: 0,12,0,12;");

        btnEntrar = new JButton("Entrar");
        btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnEntrar.setBackground(COR_PRIMARIA);
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setPreferredSize(new Dimension(320, 42));
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEntrar.putClientProperty(FlatClientProperties.STYLE, "arc: 20; borderWidth: 0; focusWidth: 0;");

        btnCriarConta = new JButton("Criar uma conta");
        btnCriarConta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCriarConta.setBackground(new Color(243, 232, 255));
        btnCriarConta.setForeground(COR_PRIMARIA);
        btnCriarConta.setPreferredSize(new Dimension(320, 40));
        btnCriarConta.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCriarConta.putClientProperty(FlatClientProperties.STYLE, "arc: 20; borderWidth: 0; focusWidth: 0;");
    }

    private void montarTela() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(COR_FUNDO);

        // --- SIDEBAR INSTITUCIONAL ---
        JPanel sidebar = new JPanel(new GridBagLayout());
        sidebar.setBackground(COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setBorder(new EmptyBorder(30, 24, 30, 24));

        JPanel conteudoSidebar = new JPanel();
        conteudoSidebar.setLayout(new BoxLayout(conteudoSidebar, BoxLayout.Y_AXIS));
        conteudoSidebar.setOpaque(false);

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
        logoCirculo.setPreferredSize(new Dimension(96, 96));
        logoCirculo.setMaximumSize(new Dimension(96, 96));
        logoCirculo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconeLogo = new JLabel("💜");
        iconeLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));
        logoCirculo.add(iconeLogo);

        JLabel lblMarca = new JLabel("Rede Lilás");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblMarca.setForeground(Color.WHITE);
        lblMarca.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSlogan = new JLabel("<html><center>Um espaço seguro de acolhimento,<br>escuta e apoio na universidade.</center></html>");
        lblSlogan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSlogan.setForeground(new Color(230, 210, 245));
        lblSlogan.setAlignmentX(Component.CENTER_ALIGNMENT);

        conteudoSidebar.add(logoCirculo);
        conteudoSidebar.add(Box.createVerticalStrut(16));
        conteudoSidebar.add(lblMarca);
        conteudoSidebar.add(Box.createVerticalStrut(10));
        conteudoSidebar.add(lblSlogan);

        sidebar.add(conteudoSidebar);
        root.add(sidebar, BorderLayout.WEST);

        // --- ÁREA CENTRAL COM CARD ---
        JPanel areaCentral = new JPanel(new GridBagLayout());
        areaCentral.setBackground(COR_FUNDO);
        areaCentral.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel cardLogin = new JPanel(new GridBagLayout());
        cardLogin.setBackground(Color.WHITE);
        cardLogin.setBorder(new EmptyBorder(36, 44, 36, 44));
        cardLogin.putClientProperty(FlatClientProperties.STYLE, "arc: 24;");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblTitulo = new JLabel("Bem-vinda de volta! 💜");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(COR_TEXTO_TITULO);
        cardLogin.add(lblTitulo, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 22, 0);
        JLabel lblSubtitulo = new JLabel("Faça login para acessar a Rede Lilás.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(COR_TEXTO_SEC);
        cardLogin.add(lblSubtitulo, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lblEmail = new JLabel("E-mail");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEmail.setForeground(COR_TEXTO_TITULO);
        cardLogin.add(lblEmail, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        cardLogin.add(txtEmail, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lblSenha = new JLabel("Senha");
        lblSenha.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSenha.setForeground(COR_TEXTO_TITULO);
        cardLogin.add(lblSenha, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 22, 0);
        cardLogin.add(txtSenha, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 18, 0);
        cardLogin.add(btnEntrar, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 8, 0);
        JLabel lblCadastro = new JLabel("Ainda não faz parte da rede?", SwingConstants.CENTER);
        lblCadastro.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblCadastro.setForeground(COR_TEXTO_SEC);
        cardLogin.add(lblCadastro, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        cardLogin.add(btnCriarConta, gbc);

        areaCentral.add(cardLogin);
        root.add(areaCentral, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void configurarEventos() {
        btnEntrar.addActionListener(e -> {
            String email = txtEmail.getText().trim();
            String senha = new String(txtSenha.getPassword());

            Usuario usuario = controller.fazerLogin(email, senha);
            if (usuario == null) {
                return;
            }

            JOptionPane.showMessageDialog(this, "Bem-vinda(o), " + usuario.getNome() + "!");

            if ("ADMINISTRADOR".equalsIgnoreCase(usuario.getTipo())) {
                new JanelaAdministrador().setVisible(true);
            } else {
                new HomeView(usuario).setVisible(true);
            }
            dispose();
        });

        btnCriarConta.addActionListener(e -> {
            new CadastroView().setVisible(true);
            dispose();
        });

        txtSenha.addActionListener(e -> btnEntrar.doClick());
    }


}