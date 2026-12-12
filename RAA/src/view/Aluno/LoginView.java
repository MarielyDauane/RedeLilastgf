package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import controller.UsuarioController;
import model.Usuario;
import view.Componentes.Botoes;
import view.Componentes.CartaoArredondado;
import view.Componentes.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginView extends JFrame {

    private final UsuarioController controller = new UsuarioController();

    private JTextField txtEmail;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JButton btnCriarConta;

    public LoginView() {
        setTitle("Login - Rede Lilás");
        setSize(960, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        inicializarComponentes();
        montarTela();
        configurarEventos();
    }

    private void inicializarComponentes() {
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(330, 40));
        txtEmail.setFont(Tema.fonte(Font.PLAIN, 14));
        txtEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "seu.email@unifesspa.edu.br");
        txtEmail.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,12,0,12;");

        txtSenha = new JPasswordField();
        txtSenha.setPreferredSize(new Dimension(330, 40));
        txtSenha.setFont(Tema.fonte(Font.PLAIN, 14));
        txtSenha.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Digite sua senha");
        txtSenha.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; showRevealButton: true; margin: 0,12,0,12;");

        btnEntrar = Botoes.primario("Entrar", null);
        btnEntrar.setPreferredSize(new Dimension(330, 42));

        btnCriarConta = Botoes.contorno("Criar uma conta", Tema.PRIMARIA_ESCURA);
        btnCriarConta.setPreferredSize(new Dimension(330, 40));
    }

    private void montarTela() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Tema.FUNDO_APP);

        // Lateral esquerda: marca (símbolo + nome) sobre fundo desenhado, sem imagem retangular
        PainelMarca lateral = new PainelMarca(380);
        root.add(lateral, BorderLayout.WEST);

        // Área direita com cartão no padrão das telas de Comunidade
        JPanel areaCentral = new JPanel(new GridBagLayout());
        areaCentral.setBackground(Tema.FUNDO_APP);
        areaCentral.setBorder(new EmptyBorder(24, 36, 24, 36));

        CartaoArredondado cardLogin = new CartaoArredondado(Tema.BRANCO, null, 24, true);
        cardLogin.setPreenchimento(34, 40);
        cardLogin.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblTitulo = new JLabel("Bem-vinda de volta!");
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 26));
        lblTitulo.setForeground(Tema.PRIMARIA_ESCURA);
        cardLogin.add(lblTitulo, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 22, 0);
        JLabel lblSubtitulo = new JLabel("Faça login para acessar a Rede Lilás.");
        lblSubtitulo.setFont(Tema.fonte(Font.PLAIN, 14));
        lblSubtitulo.setForeground(Tema.TEXTO_SUAVE);
        cardLogin.add(lblSubtitulo, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lblEmail = new JLabel("E-mail");
        lblEmail.setFont(Tema.fonte(Font.BOLD, 13));
        lblEmail.setForeground(Tema.PRIMARIA_ESCURA);
        cardLogin.add(lblEmail, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        cardLogin.add(txtEmail, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lblSenha = new JLabel("Senha");
        lblSenha.setFont(Tema.fonte(Font.BOLD, 13));
        lblSenha.setForeground(Tema.PRIMARIA_ESCURA);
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
        lblCadastro.setFont(Tema.fonte(Font.PLAIN, 13));
        lblCadastro.setForeground(Tema.TEXTO_SUAVE);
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
                new view.Adm.JanelaAdministrador(model.Administrador.de(usuario)).setVisible(true);
            } else if ("GESTOR_INSTITUCIONAL".equalsIgnoreCase(usuario.getTipo())) {
                new view.Gestor.HomeGestorView(usuario).setVisible(true);
            }
            else if ("VOLUNTARIO".equalsIgnoreCase(usuario.getTipo())) {
                new view.Voluntario.HomeVoluntarioView(usuario).setVisible(true);
            }
            else {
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